package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.automotor.dto.api.*;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHConItemsVehIn;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.jpa.repository.*;
import co.gov.runt.rna.carga.automotor.service.*;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.dto.ArchivoAdjuntoDTO;
import co.gov.runt.rna.carga.pmvc.dto.OutValidacionesModernizacionDTO;
import co.gov.runt.rna.carga.pmvc.dto.TipoAnexoDTO;
import co.gov.runt.rna.carga.pmvc.enums.EstadosCodigosModernizacionEnum;
import co.gov.runt.rna.carga.pmvc.enums.TecnologiasLimpiasEnum;
import co.gov.runt.rna.carga.pmvc.jpa.repository.LiquidacionProcesoRepository;
import co.gov.runt.rna.carga.pmvc.jpa.repository.MotivoCancelacionRepository;
import co.gov.runt.rna.carga.pmvc.jpa.repository.SolicitudAutRegistroInicialArchivosRepository;
import co.gov.runt.rna.carga.pmvc.jpa.repository.TramprocliqRepository;
import co.gov.runt.rna.carga.pmvc.library.dto.CambioEstadoPMVCIn;
import co.gov.runt.rna.carga.pmvc.library.enums.CasosUsoPmvcEnum;
import co.gov.runt.rna.carga.pmvc.library.enums.ConstantesKeysPmvcEnum;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.pmvc.library.service.ICambiarEstadoService;
import co.gov.runt.rna.carga.pmvc.library.service.INotificacionModernizacionService;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.pmvc.service.IAutorizacionRegIniService;
import co.gov.runt.rna.carga.pmvc.service.ICoordinarModernizacionService;
import co.gov.runt.rna.carga.pmvc.service.ITrazabilidadService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.dto.*;
import co.gov.runt.rna.carga.utilidades.dto.external.ConceptoDto;
import co.gov.runt.rna.carga.utilidades.dto.external.TransLiquidacionOutDTO;
import co.gov.runt.rna.carga.utilidades.dto.external.TransversalesLiquidacionDTO;
import co.gov.runt.rna.carga.utilidades.enums.*;
import co.gov.runt.rna.carga.utilidades.jpa.repository.*;
import co.gov.runt.rna.carga.utilidades.service.*;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.model.trazaModel.TrazaUsuarioInDTO;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación para IAutorizacionRegIniService
 *
 * @author David Pinillos
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AutorizacionRegIniService implements IAutorizacionRegIniService {

  private final IFthService iFthService;
  private final IGeneralService iGeneralService;
  private final IPersonaService iPersonaService;
  private final IRecaudosService iRecaudosService;
  private final IAutomotorService iAutomotorService;
  private final EmpresaRepository empresaRepository;
  private final IDocumentoService iDocumentoService;
  private final InformacionUsuario informacionUsuario;
  private final IPropietarioService iPropietarioService;
  private final TipoIdentRepository tipoIdentRepository;
  private final ITrazabilidadService iTrazabilidadService;
  private final IComConstanteService iComConstanteService;
  private final ModernizacionService modernizacionService;
  private final ICambiarEstadoService iCambiarEstadoService;
  private final ISolicitudPmvcService iSolicitudPmvcService;
  private final ISolicitudINVCService iSolicitudINVCService;
  private final TramprocliqRepository tramprocliqRepository;
  private final ISubTipoProcesoService iSubTipoProcesoService;
  private final ITipoCombustibleService iTipoCombustibleService;
  private final SolicitudPmvcRepository solicitudPmvcRepository;
  private final SolicitudPnvcRepository solicitudPnvcRepository;
  private final SmRaPolcauproRepository smRaPolcauproRepository;
  private final SmRaCercumvehRepository smRaCercumvehRepository;
  private final SmRaCercumreqRepository smRaCercumreqRepository;
  private final ISolicitudModernizacion iSolicitudModernizacion;
  private final PersonaNaturalRepository personaNaturalRepository;
  private final IInfoTecnicaAutomService iInfoTecnicaAutomService;
  private final ISolicitudCiudadanoService iSolicitudCiudadanoService;
  private final RaCercumvehFinalRepository raCercumvehFinalRepository;
  private final RaCercumreqFinalRepository raCercumreqFinalRepository;
  private final PersonaCiudadanoRepository personaCiudadanoRepository;
  private final MotivoCancelacionRepository motivoCancelacionRepository;
  private final MensajesValidacionRepository mensajesValidacionRepository;
  private final LiquidacionProcesoRepository liquidacionProcesoRepository;
  private final LiquidacionCiudadanoRepository liquidacionCiudadanoRepository;
  private final ICoordinarModernizacionService iCoordinarModernizacionService;
  private final SolicitudModernizacionRepository solicitudModernizacionRepository;
  private final INotificacionModernizacionService iNotificacionModernizacionService;
  private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  private final AnexosAutorizacionRegistroInicialRepository anexosAutorizacionRegistroInicialRepository;
  private final SolicitudAutRegistroInicialArchivosRepository solicitudAutRegistroInicialArchivosRepository;

  @Override
  public MensajeCargaOUT validarTarifa(Long idSolicitud) {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT(Boolean.FALSE, null);
    LiquidacionCiudadanoEntity liquidacionCiudadano = null;

    List<LiquidacionCiudadanoEntity> listaLiquidacionCiudadano = liquidacionCiudadanoRepository
        .buscarPorSolicitudProcesoCiudadano(idSolicitud);

    if (!listaLiquidacionCiudadano.isEmpty()) {
      liquidacionCiudadano = listaLiquidacionCiudadano.get(0);
    }
    if (liquidacionCiudadano == null) {
      return mensajeOut;
    }
    if (!liquidacionCiudadano.getLqprocesosEstado().equals("PAGADO")) {
      return new MensajeCargaOUT(Boolean.TRUE, liquidacionCiudadano.getLiquidacionProcesoHQ().getId().toString());
    }
    return mensajeOut;
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
  public MensajeCargaOUT registrarAutorizacionRegistroInicial(
      AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);
    log.info(">>>> CUR0678 >>> Registrando informacion <<< <<<");

    AutorizacionRegistroInicialOutDTO autorizacionRegistroInicialOutDTO = new AutorizacionRegistroInicialOutDTO();
    try {
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());

      MensajeCargaOUT validaciones = validacionesPlacasCanceladasReposicion(autorizacionRegistroInicialDTO);
      if (validaciones.getCodigoResultado().equals(CodigoRespuestaEnum.FALLIDO.toString())) {
        return validaciones;
      }
      OutValidacionesModernizacionDTO outValidacionesModernizacionDTO = (OutValidacionesModernizacionDTO) validaciones
          .getContenido();

      if (!validaciones.isExitoso()
          && outValidacionesModernizacionDTO.getRespuestaValidacion() != null) {
        StringBuilder cadena = new StringBuilder();
        for (RespuestaValidacion respuestaValidacion : outValidacionesModernizacionDTO.getRespuestaValidacion()) {
          cadena.append(respuestaValidacion).append(" ");
        }
        mensajeCargaOUT.setMensaje(cadena.toString());
        return mensajeCargaOUT;
      }

      autorizacionRegistroInicialOutDTO.setEquivalencias(false);

      mensajeCargaOUT = validacionesRegistro(autorizacionRegistroInicialDTO);
      mensajeCargaOUT.setExitoso(Boolean.TRUE);
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());

      // se guarda la informacionñ
      SolicitudModernizacionEntity solicitudModernizacion = iSolicitudModernizacion
          .getById(autorizacionRegistroInicialDTO.getSolicitud());
      boolean existesolicitudModernizacion = solicitudModernizacion != null;

      asociarVehiculosRegistroInicial(autorizacionRegistroInicialDTO);

      cambiarEstado(autorizacionRegistroInicialDTO);

      SmRaCercumreqEntity certCumpRequisitos = guardarAutorizacion(autorizacionRegistroInicialDTO,
          solicitudModernizacion);

      autorizacionRegistroInicialOutDTO.setIdSolicitud(existesolicitudModernizacion && solicitudModernizacion.getSolicitudProcesoCiudadano().getId() !=null?
          solicitudModernizacion.getSolicitudProcesoCiudadano().getId(): null);

      // Validar en leasing que el propietario no sea igual al locatario
      boolean esLeasing = "L".equals(autorizacionRegistroInicialDTO.getTipoPropiedad());
      if (autorizacionRegistroInicialDTO.getListaPropietarios() != null) {
        if (esLeasing) {
          registrarPropietarios(
              autorizacionRegistroInicialDTO.getListaLocatarios(), certCumpRequisitos);
        } else {
          registrarPropietarios(
              autorizacionRegistroInicialDTO.getListaPropietarios(), certCumpRequisitos);
        }
      }

      if (autorizacionRegistroInicialDTO.getListaAnexos() != null
          && existesolicitudModernizacion) {
        guardarArchivosAdjuntos(
            autorizacionRegistroInicialDTO.getListaAnexos(), solicitudModernizacion);
      }

      // *********************************************************************************
      // Log Negocio
      // *********************************************************************************
      iTrazabilidadService.insertarTrazaNegocio(
              existesolicitudModernizacion ? solicitudModernizacion.getSolicitudProcesoCiudadano().getId().toString() : null,
              TipoTramiteEnum.INVC.getDescripcion(),
          "REGISTRO INICIAL",
          ConstantesPmvc.PMVC_MJS_VAL_LOG_NEGOCIO, ConstantesPmvc.ID_AUTORIDAD_TRANSITO);

      // *********************************************************************************
      // Log Usuario
      // *********************************************************************************
      iTrazabilidadService.insertarTrazaUsuario(
              CasosUsoPmvcEnum.CUR0678.toString(), ConstantesPmvc.REGISTRO,
              MessageFormat.format(
                      ConstantesPmvc.MSJ_LOG_USUARIO_REGINI,
                      certCumpRequisitos.getIdRegistroCertificadoCumplimientoReq()),
              co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum.EXITOSO);

      // FB->33
      enviarCorreo(solicitudModernizacion);

      log.info("=== cambiarEstadoSolicitudAsociada ===");
      // Se agrega el cambio de estado a registro inicial de la solicitud asociada
      // para continuar
      // con el flujo de solicitud de incentivo
      // ---------------------------------------- CUR01112 --------------------------
      cambiarEstadoSolicitudAsociada(autorizacionRegistroInicialDTO);
    } catch (Exception exception) {
      log.info("Error en registrarAutorizacionRegistroInicial", exception);
      mensajeCargaOUT.setExitoso(Boolean.FALSE);
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
      mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
      mensajeCargaOUT.setMensaje(
          "Se ha presentado un error, por favor contacte al administrador del sistema.");
    }
    mensajeCargaOUT.setContenido(autorizacionRegistroInicialDTO);
    return mensajeCargaOUT;
  }

  private MensajeCargaOUT validacionesRegistro(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);
    AutorizacionRegistroInicialOutDTO autorizacionRegistroInicialOutDTO = new AutorizacionRegistroInicialOutDTO();
    // Validar Ejes
    if (autorizacionRegistroInicialDTO.getInformacionAutomotor().getEjes() == null
        || autorizacionRegistroInicialDTO.getInformacionAutomotor().getEjes() == 0) {
      mensajeCargaOUT.setMensaje(
          "El vehículo tiene una configuración no válida para el proceso de modernización de"
              + " vehículos de carga");
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
      return mensajeCargaOUT;
    }
    // FB->23 Validar pago
    if (ConstantesPmvc.VALIDAR_PAGO_SOLICITUD) {
      // FB -> 30
      String configuracionVehNue = autorizacionRegistroInicialDTO.getInformacionAutomotor().getConfiguracion();
      List<String> configuracionesVehAnt = new ArrayList<>();
      for (InformacionAutomotorDTO automotorDTO : autorizacionRegistroInicialDTO.getListaVehiculos()) {
        ConsultarInfoTecnicaOut consultarInfoTecnicaVehAnt = iInfoTecnicaAutomService
            .getInfoTecnicaByPlaca(automotorDTO.getPlaca());
        configuracionesVehAnt.add(consultarInfoTecnicaVehAnt.getConfiguracion());
      }
      if (!autorizacionRegistroInicialDTO.isReenvio()) {
        log.info(
            ">>>> CUR0678 >>> Validando configuracion. >>> Viejo {0} vs Nuevo {1}",
            new Object[] { configuracionesVehAnt.get(0), configuracionVehNue });
        List<Configuracion> configuraciones = iGeneralService.getConfiguracionesMenores(configuracionesVehAnt.get(0));
        boolean confValida = false;
        if (!configuracionVehNue.equals(configuracionesVehAnt.get(0))
            && configuracionesVehAnt.size() == 1) {
          validaConfiguracionEquivalencia(configuraciones, configuracionVehNue, confValida,
              autorizacionRegistroInicialOutDTO);
        }
      }
      MensajeCargaOUT validarLeasing = validarEsLeasing(autorizacionRegistroInicialDTO);
      if (validarLeasing.isExitoso()) {
        validarLeasing.setExitoso(Boolean.TRUE);
        validarLeasing.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
        validarLeasing.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
        return validarLeasing;
      }
      mensajeCargaOUT = validarFthNoNullVacio(autorizacionRegistroInicialDTO);
    }
    return mensajeCargaOUT;
  }

  private MensajeCargaOUT validaConfiguracionEquivalencia(List<Configuracion> configuraciones,
      String configuracionVehNue, boolean confValida,
      AutorizacionRegistroInicialOutDTO autorizacionRegistroInicialOutDTO) {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    for (Configuracion conf : configuraciones) {
      if (conf.getNombre().equals(configuracionVehNue)) {
        confValida = true;
        break;
      }
    }
    if (!confValida) {
      List<EquivalenciaConfiguracion> equivalencias = iGeneralService
          .getEquivalenciaConfiguraciones(configuracionVehNue);
      autorizacionRegistroInicialOutDTO.setListaConfiguracion(equivalencias);
      autorizacionRegistroInicialOutDTO.setEquivalencias(Boolean.TRUE);
      mensajeCargaOUT.setContenido(autorizacionRegistroInicialOutDTO);
      return mensajeCargaOUT;
    }
    return mensajeCargaOUT;
  }

  private MensajeCargaOUT validarEsLeasing(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.TRUE, null);
    // Validar en leasing que el propietario no sea igual al locatario
    boolean esLeasing = "L".equals(autorizacionRegistroInicialDTO.getTipoPropiedad());

    if (esLeasing) {
      if (autorizacionRegistroInicialDTO.getListaPropietarios() == null
          || autorizacionRegistroInicialDTO.getListaPropietarios().isEmpty()) {
        mensajeCargaOUT.setMensaje(ConstantesPmvc.PMVC_MJS_REG_INI_LEAS_NO_PROP);
        mensajeCargaOUT.setExitoso(Boolean.FALSE);
        return mensajeCargaOUT;
      }
      if (autorizacionRegistroInicialDTO.getListaLocatarios() == null
          || autorizacionRegistroInicialDTO.getListaLocatarios().isEmpty()) {
        mensajeCargaOUT.setMensaje(ConstantesPmvc.PMVC_MJS_REG_INI_LEAS_NO_LOC);
        mensajeCargaOUT.setExitoso(Boolean.FALSE);
        return mensajeCargaOUT;
      }
      PropietarioDTO propietario = autorizacionRegistroInicialDTO.getListaPropietarios().get(0);
      for (PropietarioDTO locatario : autorizacionRegistroInicialDTO.getListaLocatarios()) {
        if (propietario.getTipoDoc().equals(locatario.getTipoDoc())
            && propietario.getNumDoc().equals(locatario.getNumDoc())) {
          mensajeCargaOUT.setMensaje(
              ConstantesPmvc.PMVC_MJS_REG_INI_LEAS_LOC_PROP_EQUALS
                  .replace("{0}", locatario.getTipoDoc())
                  .replace("{1}", locatario.getNumDoc()));
          mensajeCargaOUT.setExitoso(Boolean.FALSE);
          return mensajeCargaOUT;
        }
      }
    }
    return mensajeCargaOUT;
  }

  private MensajeCargaOUT validarFthNoNullVacio(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO)
      throws ElementoNoEncontradoException {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();

    // FB-> 31 Valida fth carroceria no null o vacio
    if (autorizacionRegistroInicialDTO.getInformacionAutomotor().getFthCarroceria() != null
        && !autorizacionRegistroInicialDTO
            .getInformacionAutomotor()
            .getFthCarroceria()
            .isEmpty()) {
      mensajeCargaOUT.setMensaje(
          mensajesValidacionRepository
              .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VALOK_REGAUTINI_A)
              .getMensajesvalMsj());
      autorizacionRegistroInicialDTO
          .getInformacionAutomotor()
          .setFthCarroceria(
              autorizacionRegistroInicialDTO
                  .getInformacionAutomotor()
                  .getFthCarroceria()
                  .toUpperCase());
    } else {
      if (validarRequierePago(autorizacionRegistroInicialDTO.getModernizacion())
          && validarBenificioCrei(autorizacionRegistroInicialDTO.getModernizacion())
              .getCodigoRespuesta()
              .equals(CodigoRespuestaEnum.EXITOSO.toString())) {
        mensajeCargaOUT.setMensaje(
            mensajesValidacionRepository
                .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VALOK_REGAUTINI_C)
                .getMensajesvalMsj());
      } else {
        mensajeCargaOUT.setMensaje(
            mensajesValidacionRepository
                .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VALOK_REGAUTINI_B)
                .getMensajesvalMsj());
      }
    }
    return mensajeCargaOUT;
  }

  private void cambiarEstado(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) throws Exception {

    asociarVehiculosRegistroInicial(autorizacionRegistroInicialDTO);
    if (validarRequierePago(autorizacionRegistroInicialDTO.getModernizacion())
        && validarBenificioCrei(autorizacionRegistroInicialDTO.getModernizacion())
            .getCodigoRespuesta()
            .equals(CodigoRespuestaEnum.EXITOSO.toString())) {
      // ---------------------------------------- CUR01112 --------------------------
      cambiarEstadoSolicitud(
          autorizacionRegistroInicialDTO.getModernizacion(),
          EstadosCodigosModernizacionEnum.PENDIENTE_PAGO_CREI.getCodigo(),
          null);
    } else {
      // ---------------------------------------- CUR01112 --------------------------
      cambiarEstadoSolicitud(
          autorizacionRegistroInicialDTO.getModernizacion(),
          EstadosCodigosModernizacionEnum.APROBADA.getCodigo(),
          null);
    }
  }

  public SmRaCercumreqEntity guardarAutorizacion(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO,
      SolicitudModernizacionEntity solicitudModernizacion) {
    Date fechaSistema = new Date();
    log.info(">>>> CUR0678 >>> GUARDANDO AUTORIZACION REGISTRO INICIAL <<< <<<");
    SmRaCercumreqEntity certCumpRequisitos = new SmRaCercumreqEntity();
    certCumpRequisitos.setVehAutomotor(
        autorizacionRegistroInicialDTO.getInformacionAutomotor().getId());
    certCumpRequisitos.setCapacidadCarga(
        autorizacionRegistroInicialDTO.getInformacionAutomotor().getCapacidad());
    if (autorizacionRegistroInicialDTO.getInformacionAutomotor().getIdClaseVehiculo() != null) {
      certCumpRequisitos.setClaseVehiculo(
          autorizacionRegistroInicialDTO
              .getInformacionAutomotor()
              .getIdClaseVehiculo()
              .shortValue());
    }
    certCumpRequisitos.setConfiguracion(
        autorizacionRegistroInicialDTO.getInformacionAutomotor().getConfiguracion());
    certCumpRequisitos.setCorreoSolicitante(
        solicitudModernizacion.getSolicitudProcesoCiudadano().getPersonaCrei().getEmail());

    certCumpRequisitos.setEstadoCertificado(ConstantesPmvc.CERTIFICADO_SOLICITADO);
    certCumpRequisitos.setEstadoDocumento(ConstantesPmvc.CERTIFICADO_ESTADO_DOCUMENTO);
    certCumpRequisitos.setTipoCertificadoReposicion(
        ConstantesPmvc.CERTIFICADO_TIPO_CERTIFICADO);
    certCumpRequisitos.setIdEntidadTransito(
        Long.parseLong(ConstantesPmvc.CERTIFICADO_AUTORIDAD));
    certCumpRequisitos.setNroCertificado(null);
    certCumpRequisitos.setFechaExpedicionCertificado(fechaSistema);
    certCumpRequisitos.setFechaRegistro(fechaSistema);
    certCumpRequisitos.setFichaTecnicaHomologacionCarroceria(
        autorizacionRegistroInicialDTO.getInformacionAutomotor().getFthCarroceria());
    certCumpRequisitos.setFichaTecnicaHomologacionVehiculo(
        autorizacionRegistroInicialDTO.getInformacionAutomotor().getFthChasis());

    certCumpRequisitos.setCercumreqIdregdocHq(null);

    certCumpRequisitos.setIpRegistro(informacionUsuario.getIp());
    certCumpRequisitos.setEjesVehiculo(
        autorizacionRegistroInicialDTO.getInformacionAutomotor().getEjes().shortValue());
    if (autorizacionRegistroInicialDTO.getInformacionAutomotor().getPbv() != null) {
      certCumpRequisitos.setPesoBrutoVehicular(
          new BigDecimal(autorizacionRegistroInicialDTO.getInformacionAutomotor().getPbv()));
    }
    certCumpRequisitos.setIdProcesoPmvc(
        String.valueOf(solicitudModernizacion.getSmodercargId()));
    certCumpRequisitos.setCarroceriaVehiculo(
        autorizacionRegistroInicialDTO.getInformacionAutomotor().getIdTipoCarroceria() != null
            ? autorizacionRegistroInicialDTO
                .getInformacionAutomotor()
                .getIdTipoCarroceria()
                .shortValue()
            : null);
    certCumpRequisitos.setTipoServicioCodigo(
        autorizacionRegistroInicialDTO
            .getInformacionAutomotor()
            .getIdTipoServicio()
            .shortValue());
    certCumpRequisitos.setUsuarioAccionRegistra(informacionUsuario.getNumDocUsuario());
    certCumpRequisitos.setIdAutorizacion(Short.parseShort("1"));
    certCumpRequisitos.setTipoProdAut(autorizacionRegistroInicialDTO.getTipoPropiedad());

    certCumpRequisitos.setFthManual((autorizacionRegistroInicialDTO.isFthManual()) ? "S" : "N");

    establecerTipoProceso(solicitudModernizacion, certCumpRequisitos);

    // Validar en leasing que el propietario no sea igual al locatario
    boolean esLeasing = "L".equals(autorizacionRegistroInicialDTO.getTipoPropiedad());
    if (esLeasing) {
      PropietarioDTO propietario = autorizacionRegistroInicialDTO.getListaPropietarios().get(0);
      certCumpRequisitos.setIdPersonaLeasing(propietario.getId());
    }
    smRaCercumreqRepository.save(certCumpRequisitos);

    log.info(">>>> CUR0678 >>> Certificado Ok!!!");

    // Datos de los propietarios
    StringBuilder infoPropietarios = new StringBuilder();
    if (autorizacionRegistroInicialDTO.getListaPropietarios() != null
        && !autorizacionRegistroInicialDTO.getListaPropietarios().isEmpty()) {
      for (PropietarioDTO propietarioDTO : autorizacionRegistroInicialDTO.getListaPropietarios()) {
        infoPropietarios
            .append(propietarioDTO.getTipoDoc())
            .append(propietarioDTO.getNumDoc())
            .append(",");
      }
    }
    guardarDatosVehiculos(autorizacionRegistroInicialDTO, certCumpRequisitos);
    return certCumpRequisitos;
  }

  private void guardarDatosVehiculos(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO,
      SmRaCercumreqEntity certCumpRequisitos) {

    // Datos de los vehiculos
    if (autorizacionRegistroInicialDTO.getListaVehiculos() != null
        && !autorizacionRegistroInicialDTO.getListaVehiculos().isEmpty()) {
      for (InformacionAutomotorDTO informacionAutomotorDTO : autorizacionRegistroInicialDTO.getListaVehiculos()) {
        SmRaCercumvehEntity certCumpVehiculo = new SmRaCercumvehEntity();
        certCumpVehiculo.setVehAutomotor(informacionAutomotorDTO.getId());
        certCumpVehiculo.setCapacidadCargaRNA(
            informacionAutomotorDTO.getCapacidad() != null
                ? Long.parseLong(informacionAutomotorDTO.getCapacidad())
                : null);
        certCumpVehiculo.setCercumvehCercumreqIdregdoc(certCumpRequisitos);
        certCumpVehiculo.setPlaca(informacionAutomotorDTO.getPlaca());
        certCumpVehiculo.setTransferencia(ConstantesPmvc.NO);
        certCumpVehiculo.setPesoBrutoAutorizado(
            informacionAutomotorDTO.getPbv() != null
                ? BigDecimal.valueOf(Integer.parseInt(informacionAutomotorDTO.getPbv()))
                : null);
        if ("CD".equals(autorizacionRegistroInicialDTO.getTipoPropiedad())) {
          certCumpVehiculo.setCedeDerechos(ConstantesPmvc.SI);
        } else {
          certCumpVehiculo.setCedeDerechos(ConstantesPmvc.NO);
        }
        smRaCercumvehRepository.save(validarPbv(informacionAutomotorDTO, certCumpVehiculo));
      }
    }
    log.info(">>>> CUR0678 >>> Vehiculos Certificado Ok!!!");
  }

  private SmRaCercumvehEntity validarPbv(InformacionAutomotorDTO informacionAutomotorDTO,
      SmRaCercumvehEntity certCumpVehiculo) {
    if (informacionAutomotorDTO.getPbv() != null) {
      certCumpVehiculo.setPesoBrutoVehicularRNA(
          BigDecimal.valueOf(
              informacionAutomotorDTO.getPbv() != null
                  ? Integer.parseInt(informacionAutomotorDTO.getPbv())
                  : null));
    }
    return certCumpVehiculo;
  }

  private void enviarCorreo(SolicitudModernizacionEntity solicitudModernizacion) {
    try {
      iNotificacionModernizacionService.enviarCorreoNotificacion(
          solicitudModernizacion.getSolicitudProcesoCiudadano().getId(), null);
      log.info(">>>> CUR0678 >>> Envio notificacion correo Ok!!!");
    } catch (Exception e) {
      log.info(
          ">>>> CUR0678 >>> Error al enviar la notificacion de correo electronico, error {}",
          e.getMessage());
    }
  }

  @Override
  public MensajeCargaOUT obtenerTipoAutorizacion(String placa) {
    //Valida que la matricula del vehiculo asociado al usuario se encuentre
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.FALSE, null);
    Automotor automotor = iAutomotorService.getByPlaca(placa);
    if (ConstantesPmvc.ESTADO_VEHICULO_CANCELADO.equals(automotor.getEstado())) {
      respuesta.setExitoso(Boolean.TRUE);
      respuesta.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      respuesta.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    }
    return respuesta;
  }

  @Override
  public MensajeCargaOUT buscarAutorizacionRegIni(String nroVIN) throws ErrorGeneralException {
    //permite obtener la info automotor segun filtro de busqueda
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);

    List<Automotor> automotorLista = iAutomotorService.consultarVehiculoPorVinLista(nroVIN);
    if (automotorLista.isEmpty()){
      mensajeCargaOUT.setMensaje(ConstantesPmvc.VEHICULO_NO_ENCONTRADO);
      return mensajeCargaOUT;
    }
    for (Automotor automotor : automotorLista) {
      List<InformacionAutomotorDTO> listaAutomotorDTO = new ArrayList<>();
      InformacionAutomotorDTO infveh = automotorToDTO(automotor);
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut1 = iInfoTecnicaAutomService
          .consultarInfoTecnica(automotor.getNroRegistro());
      if (consultarInfoTecnicaOut1.getPeso() != null) {
        infveh.setPbv(String.valueOf(consultarInfoTecnicaOut1.getPeso().intValue()));
      }
      if (consultarInfoTecnicaOut1.getEjes() != null) {
        infveh.setEjes((int) consultarInfoTecnicaOut1.getEjes());
      }
      if (consultarInfoTecnicaOut1.getCapacidadCarga() != null) {
        infveh.setCapacidad(consultarInfoTecnicaOut1.getCapacidadCarga().toString());
      }
      infveh.setTipoCombustible(consultarInfoTecnicaOut1.getTipoCombustibleDescrip());
      listaAutomotorDTO.add(infveh);

      mensajeCargaOUT.setExitoso(Boolean.TRUE);
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeCargaOUT.setContenido(listaAutomotorDTO);
    }
    return mensajeCargaOUT;
  }

  @Override
  public MensajeCargaOUT realizarValidacionesVIN(InformacionAutomotorDTO automotor)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    //Validaciones del vehiculo nuevo a reponer.
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.FALSE, null);
    // FB -> 8
    if (!smRaCercumreqRepository.findById(automotor.getId()).isEmpty()
        || !raCercumreqFinalRepository.findByAutomotorNroregveh(automotor.getId()).isEmpty()) {
      respuesta.setMensaje(
          mensajesValidacionRepository
              .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_AUT_REC_ANU)
              .getMensajesvalMsj()
              .replace("{0}", automotor.getNroVin()));
      return respuesta;
    }
    ComConstanteEntity cteCaracteristicas = iComConstanteService.consultarConstante(
        ConstantesPmvc.GRUPO_PMVC_CON_CONSTANTE, ConstantesPmvc.VALIDAR_CARACTERISTICAS_CARGA);
    if (ConstantesPmvc.SI.equals(cteCaracteristicas.getValor())) {
      ComConstanteEntity ctePBV = iComConstanteService.consultarConstante(
          ConstantesPmvc.GRUPO_PMVC_CON_CONSTANTE, ConstantesPmvc.MINIMO_PESO_BRUTO_VEHICULAR);
      if (automotor.getPbv() == null
          || "".equals(automotor.getPbv())
          || Long.parseLong(ctePBV.getValor()) >= Long.parseLong(automotor.getPbv())) {
        respuesta.setMensaje(
            MessageFormat.format(
                mensajesValidacionRepository
                    .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_PBV_MENOR_REGINI)
                    .getMensajesvalMsj(),
                automotor.getNroVin()));
        return respuesta;
      }
      respuesta = validacionClaseCarga(automotor);
      if (automotor.getIdTipoCarroceria() != null) {
        MensajeCargaOUT validacionCarroceria = iAutomotorService.consultarCarroceriaRestringida(
            automotor.getIdTipoCarroceria().intValue(),
            TipoCertificadoReposicionEnum.GENERAL_REP.getCodigo(),
            new Date());
        if (validacionCarroceria.isExitoso()) {
          respuesta.setMensaje(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_CARROCERIA_EXENTA)
                  .getMensajesvalMsj()
                  .replace("{0}", automotor.getNroVin()));
          return respuesta;
        }
      }
    }
    MensajeCargaOUT rtaValNormCCR = validarTieneNormalizacionCCR(automotor, respuesta);
    if (rtaValNormCCR != null) {
      return rtaValNormCCR;
    }

    // Se valida si tiene una solicitud de INVC
    MensajeCargaOUT respValINVC = validarTieneINVC(automotor.getNroVin(), respuesta);
    if (respValINVC != null) {
      return respValINVC;
    }

    respuesta.setExitoso(Boolean.TRUE);
    respuesta.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
    respuesta.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    respuesta.setMensaje(null);
    return respuesta;
  }

  private MensajeCargaOUT validacionClaseCarga(InformacionAutomotorDTO automotor) throws ErrorGeneralException {
    MensajeCargaOUT respuesta = new MensajeCargaOUT();
    if (automotor.getIdClaseVehiculo() != null) {
      MensajeCargaOUT validacionCarga = iAutomotorService
          .validarClaseCarga(automotor.getIdClaseVehiculo().shortValue());
      if (!validacionCarga.isExitoso()) {
        respuesta.setMensaje(
            mensajesValidacionRepository
                .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_CLAS_NO_PERMI)
                .getMensajesvalMsj()
                .replace("{0}", automotor.getNroVin()));
        return respuesta;
      }
    }
    return respuesta;
  }

  @Override
  public MensajeCargaOUT validarPlacaCancelada(String placa) {
    //valdia si la placa de un vehiculo se encuentra en estado
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.FALSE, null);
    Automotor automotor = iAutomotorService.getByPlaca(placa);

    if (ConstantesPmvc.ESTADO_VEHICULO_CANCELADO.equals(automotor.getEstado())) {
      respuesta.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      respuesta.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      respuesta.setExitoso(Boolean.TRUE);
    }
    return respuesta;
  }

  @Override
  public MensajeCargaOUT consultarPropietarios(String placa) {
    //Propietarios del vehiculo al cual se le hara reposicion.
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);
    List<PropietarioDTO> listPropietariosDTO = new ArrayList<>();
    List<Propietario> listPropietarios = iPropietarioService.consultarPropietariosPorPlaca(placa);
    if (listPropietarios != null && !listPropietarios.isEmpty()) {
      listPropietarios.forEach(
          propietario -> {
            Optional<TipoIdentEntity> tipoIdentEntity = tipoIdentRepository.findById(propietario
                .getPersonaHQ()
                .getTipoDocumentoAbrev());
            PropietarioDTO propietarioDTO = PropietarioDTO.builder()
                .id(propietario.getId())
                .nombres(propietario.getPersonaHQ().getNombreCompletoORsocial())
                .tipoDoc(propietario.getPersonaHQ().getTipoDocumento())
                .numDoc(propietario.getPersonaHQ().getNumeroDocumento())
                .fechaPropiedad(propietario.getFechaInicioPropiedad())
                .estado(propietario.getEstado())
                .tipoDoc(tipoIdentEntity.map(TipoIdentEntity::getNombre).orElse(""))
                .tipoDocod(
                    propietario
                        .getPersonaHQ()
                        .getTipoDocumentoAbrev())
                .correo(consultarCorreo(propietario.getPersonaHQ()))
                .build();
            log.info("Propietario {}", propietarioDTO);
            listPropietariosDTO.add(propietarioDTO);
          });
    }
    mensajeCargaOUT.setExitoso(Boolean.TRUE);
    mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    mensajeCargaOUT.setContenido(listPropietariosDTO);
    return mensajeCargaOUT;
  }

  private String consultarCorreo(final PersonaHQ personaHQ) {
    String correoSalida = null;
    List<PersonaCiudadanoEntity> personaCiudadano = personaCiudadanoRepository.findByTipoDocAndNumeroDoc(personaHQ.getTipoDocumento(), personaHQ.getNumeroDocumento());
    if (!personaCiudadano.isEmpty() && personaCiudadano.get(0).getEmail() != null) {
      correoSalida = personaCiudadano.get(0).getEmail();
    } else {
      if ("N".equals(personaHQ.getTipoDocumento())) {
        List<EmpresaEntity> listEmpresa = empresaRepository.buscarEmpresasPorNit(personaHQ.getNumeroDocumento());
        correoSalida = buscarCorreoEmpresa(listEmpresa, correoSalida);
      } else {
        List<PersonaNaturalEntity> listPersonas = personaNaturalRepository.buscarListaPorTipoYNumDoc(personaHQ.getTipoDocumento(), personaHQ.getNumeroDocumento());
        for (PersonaNaturalEntity e : listPersonas) {
          if (e.getEmail() != null) {
            correoSalida = e.getEmail();
            break;
          }
        }
      }
    }
    return correoSalida != null ? correoSalida : ConstantesPmvc.MSJ_PROPIETARIO_SIN_EMAIL;
  }

  private String buscarCorreoEmpresa(List<EmpresaEntity> listEmpresa, String correoSalida) {
    if (listEmpresa != null && !listEmpresa.isEmpty()) {
      for (EmpresaEntity e : listEmpresa) {
        if (e.getEmpresaMail() != null) {
          correoSalida = e.getEmpresaMail();
          break;
        }
      }
      if (correoSalida == null) {
        correoSalida = ConstantesPmvc.MSJ_PROPIETARIO_SIN_EMAIL;
      }
    } else {
      correoSalida = ConstantesPmvc.MSJ_PROPIETARIO_SIN_EMAIL;
    }
    return correoSalida;
  }


  private void consultarLocatarios(String placa, InfoPropietarioOut infoLocatarioOutDTO) {
    //obtiene la información de los propietarios
    List<Propietario> listPropietario = iPropietarioService.consultarPropietariosPorPlaca(placa);
    List<PropietarioDTO> listPropietarioDTO;
    if (listPropietario != null && !listPropietario.isEmpty()) {
      listPropietarioDTO = new ArrayList<>();
      listPropietario.forEach(
          propietario -> {
            PropietarioDTO propietarioDTO = PropietarioDTO.builder()
                .id(propietario.getId())
                .tipoDoc(propietario.getPersonaHQ().getTipoDocumento())
                .numDoc(propietario.getPersonaHQ().getNumeroDocumento())
                .nombres(
                    propietario.getPersonaHQ().getNombreCompletoORsocial()
                        + " "
                        + (propietario.getPersonaHQ().getApellidos() != null
                            ? propietario.getPersonaHQ().getApellidos()
                            : ""))
                .correo(propietario.getPersonaHQ().getEmail())
                .build();
            log.info("Propietario {}", propietarioDTO);
            listPropietarioDTO.add(propietarioDTO);
          });
      infoLocatarioOutDTO.setListaLocatarios(listPropietarioDTO);
    }
  }

  @Override
  public MensajeCargaOUT consultaInfoPropietario(InfoPropietarioIn infoPropietarioInDTO) {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);
    InfoPropietarioOut infoLocatarioOutDTO = new InfoPropietarioOut();

    // Digito verificación
    if ("N".equals(infoPropietarioInDTO.getTipoDocumento())
        && infoPropietarioInDTO.getNumeroDocumento().length() > 9) {
      mensajeCargaOUT.setMensaje(
          mensajesValidacionRepository
              .findByMensajesvalCod(ConstantesPmvc.NUM_IDENT_INVALIDO)
              .getMensajesvalMsj());
      mensajeCargaOUT.setExitoso(Boolean.FALSE);
      return mensajeCargaOUT;
    }

    // Busca en tablas de Modernizacion
    InfoPersonaDTO infoPersona = iPersonaService.consultarinfoBasicaPorIdPersona(
        infoPropietarioInDTO.getTipoDocumento(),
        infoPropietarioInDTO.getNumeroDocumento(),
        null);

    if (!infoPersona.isExitoso()) {
      mensajeCargaOUT.setMensaje(
          ConstantesPmvc.MSJ_PERSONA_NO_REGISTRA
              + " "
              + infoPropietarioInDTO.getTipoDocumento()
              + " "
              + infoPropietarioInDTO.getNumeroDocumento());
      mensajeCargaOUT.setExitoso(Boolean.FALSE);
      return mensajeCargaOUT;
    }

    infoLocatarioOutDTO.setEmail(infoPersona.getEmail());
    infoLocatarioOutDTO.setIdPersona(infoPersona.getId());
    infoLocatarioOutDTO.setNombre(infoPersona.getNombreRazon());
    infoLocatarioOutDTO.setNumeroDocumento(infoPersona.getNumeroDocumento());
    infoLocatarioOutDTO.setTipoDocumento(infoPersona.getTipoDocumento());

    mensajeCargaOUT.setExitoso(Boolean.TRUE);
    mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
    mensajeCargaOUT.setContenido(infoLocatarioOutDTO);
    return mensajeCargaOUT;
  }

  @Override
  public MensajeCargaOUT consultaInfoLocatario(InfoPropietarioIn infoLocatarioInDTO) {
    InfoPropietarioOut infoLocatarioOutDTO = new InfoPropietarioOut();
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);
    PersonaHQEntity personaHQ = iPersonaService.obtenerPersonaPorTipoyNumDoc(
        infoLocatarioInDTO.getTipoDocumento(), infoLocatarioInDTO.getNumeroDocumento());

    // Digito verificación
    if ("N".equals(infoLocatarioInDTO.getTipoDocumento())
        && infoLocatarioInDTO.getNumeroDocumento().length() > 9) {
      mensajeCargaOUT.setMensaje(
          mensajesValidacionRepository
              .findByMensajesvalCod(ConstantesPmvc.NUM_IDENT_INVALIDO)
              .getMensajesvalMsj());
      mensajeCargaOUT.setExitoso(Boolean.TRUE);
      return mensajeCargaOUT;
    }

    if (personaHQ != null) {
      infoLocatarioOutDTO.setTipoDocumento(personaHQ.getTipoIdentEntidad().getNombre());
      infoLocatarioOutDTO.setNumeroDocumento(personaHQ.getPersonaNrodocume());
      infoLocatarioOutDTO.setIdPersona(personaHQ.getPersonaIdpersona());
      if ("N".equals(personaHQ.getTipoIdentEntidad().getId())) {
        infoLocatarioOutDTO.setEmail(personaHQ.getEmpresaEntidad().getEmpresaMail());
        infoLocatarioOutDTO.setNombre(personaHQ.getEmpresaEntidad().getEmpresaRazosocia());
      } else {
        infoLocatarioOutDTO.setEmail(personaHQ.getPersonaNatural().getEmail());
        StringBuilder nombrePersonaSB = new StringBuilder();
        nombrePersonaSB.append(personaHQ.getPersonaNatural().getNombre1());
        nombrePersonaSB.append(" ");
        if (personaHQ.getPersonaNatural().getNombre2() != null) {
          nombrePersonaSB.append(personaHQ.getPersonaNatural().getNombre2());
          nombrePersonaSB.append(" ");
        }
        nombrePersonaSB.append(personaHQ.getPersonaNatural().getApellido1());
        if (personaHQ.getPersonaNatural().getApellido2() != null) {
          nombrePersonaSB.append(personaHQ.getPersonaNatural().getApellido2());
        }
        infoLocatarioOutDTO.setNombre(nombrePersonaSB.toString());
      }
      consultarLocatarios(infoLocatarioInDTO.getPlaca(), infoLocatarioOutDTO);
      mensajeCargaOUT.setExitoso(Boolean.TRUE);
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.name());
      mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.name());
      mensajeCargaOUT.setContenido(infoLocatarioOutDTO);
    } else {
      mensajeCargaOUT.setMensaje(
          ConstantesPmvc.MSJ_PERSONA_NO_REGISTRA
              + infoLocatarioInDTO.getTipoDocumento()
              + " "
              + infoLocatarioInDTO.getNumeroDocumento());
      mensajeCargaOUT.setExitoso(Boolean.FALSE);
    }
    return mensajeCargaOUT;
  }

  @Override
  public MensajeCargaOUT consultarDatosPlacaCancelada(String placa) {
    ConsultaVehiculoDTO consultaVehiculoDTO = new ConsultaVehiculoDTO();
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);
    mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
    Automotor automotor = iAutomotorService.getByPlaca(placa);
    if (automotor != null) {
      InformacionAutomotorDTO informacionAutomotorDTO = automotorToDTO(automotor);
      if (automotor.getMotivoCancelacion() != null) {
        informacionAutomotorDTO.setMotivoCancelacion(
            motivoCancelacionRepository
                .findByNombre(automotor.getMotivoCancelacion())
                .getDescripcion());
      }
      consultaVehiculoDTO.setInformacionAutomotorDTO(informacionAutomotorDTO);
      mensajeCargaOUT.setContenido(consultaVehiculoDTO);
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeCargaOUT.setExitoso(Boolean.TRUE);
    } else {
      mensajeCargaOUT.setMensaje(
          MessageFormat.format(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_VEH_NOREGISTRADO)
                  .getMensajesvalMsj(),
              placa));
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
      mensajeCargaOUT.setExitoso(Boolean.FALSE);
    }
    return mensajeCargaOUT;
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
  public MensajeCargaOUT actualizarDocumentosSoporte(
      ActualizarDocumentosSoporteIn actualizarDocumentosSoporteIn) {
    //actualiza los archivos registrados en la tabla SM_SOLAUTREGINIFILES
    MensajeCargaOUT mensajeSalida = new MensajeCargaOUT(Boolean.FALSE, null);
    boolean estado = false;

    try {
      // se guarda la informacion
      SolicitudModernizacionEntity solicitudModernizacion = iSolicitudModernizacion
          .getById(actualizarDocumentosSoporteIn.getIdSolicitud());

      if (actualizarDocumentosSoporteIn.getListaAnexos() != null
          && !actualizarDocumentosSoporteIn.getListaAnexos().isEmpty()) {
        estado = guardarArchivosAdjuntos(
            actualizarDocumentosSoporteIn.getListaAnexos(), solicitudModernizacion);
        mensajeSalida.setExitoso(estado);
        mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
      } else {
        mensajeSalida.setExitoso(Boolean.FALSE);
        mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
        mensajeSalida.setMensaje("No existen archivos a modificar");
      }
    } catch (Exception e) {
      mensajeSalida.setExitoso(Boolean.FALSE);
      mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
      mensajeSalida.setMensaje("Se presentò un problema al actualizar los arcbivos adjuntos");

      log.info(">>>> CUR0678 >>> Error al guardar los archivos adjuntos!!! {}", e.getMessage());
    }

    try {
      SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano = iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(
          actualizarDocumentosSoporteIn.getIdSolicitud());
      TrazaUsuarioInDTO logTrazaUsuario = new TrazaUsuarioInDTO();
      logTrazaUsuario.setAccion(ConstantesPmvc.REGISTRO);
      logTrazaUsuario.setFuncionalidad(CasosUsoPmvcEnum.CUR0678.toString());

      logTrazaUsuario.setDescripcion(
          MessageFormat.format(
              ConstantesPmvc.DESC_SUBSANAR_PMVC_REGISTRO_INICIAL,
              solicitudProcesoCiudadano.getId(),
              solicitudProcesoCiudadano.getPersonaCrei().getTipoDoc(),
              solicitudProcesoCiudadano.getPersonaCrei().getNumeroDoc()));

      if (mensajeSalida.isExitoso()) {
        mensajeSalida.setExitoso(Boolean.TRUE);
        mensajeSalida.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
        mensajeSalida.setMensaje(ConstantesPmvc.PMVC_MSJ_SUBSANAR_REG_INICIAL_OK);

        EstadosCodigoDescripcionPmvcEnum estadoAnteriorConstante = EstadosCodigoDescripcionPmvcEnum
            .getEnumByNombreEstado(
                actualizarDocumentosSoporteIn.getEstadoAnterior());

        // -------------- CUR01112 ------------------------
        cambiarEstadoSolicitud(
            actualizarDocumentosSoporteIn.getIdSolicitud(),
            estadoAnteriorConstante.getDescripcion(),
            null);
        logTrazaUsuario.setResultado(
            co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum.EXITOSO);
      } else {
        mensajeSalida.setCodigoRespuesta("Error");
        logTrazaUsuario.setResultado(
            co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum.FALLIDO);
      }
      iTrazabilidadService.insertarTrazaUsuario(logTrazaUsuario.getFuncionalidad(),
              logTrazaUsuario.getAccion(), logTrazaUsuario.getDescripcion(), logTrazaUsuario.getResultado());
      log.info(">>>> CUR0678 >>> Log traza usuario Ok!!!");
    } catch (Exception e) {
      log.info(">>>> CUR0678 >>> Log traza usuario Error!!! {}", e.getMessage());
    }
    return mensajeSalida;
  }

  public InformacionAutomotorDTO automotorToDTO(Automotor automotor) {

    InformacionAutomotorDTO informacionAutomotorDTO = InformacionAutomotorDTO.builder()
        .id(automotor.getNroRegistro())
        .placa(automotor.getPlaca())
        .nroVin(automotor.getIdVehicularUnicoInternacional())
        .nroMotor(automotor.getNroMotor())
        .nroChasis(automotor.getAutomotorNrochasis())
        .nroSerie(automotor.getNroSerie())
        .marca(automotor.getMarca() != null ? automotor.getMarca().getNombre() : "")
        .linea(automotor.getLinea() != null ? automotor.getLinea().getNombre() : "")
        .color(automotor.getColor() != null ? automotor.getColor().getColorPrimario() : "")
        .modelo(BigDecimal.valueOf(automotor.getModelo()))
        .idTipoCarroceria(
                automotor.getTipoCarroceria() != null
                    ? Long.valueOf(automotor.getTipoCarroceria().getId())
                    : null)
        .tipoCarroceria(
            automotor.getTipoCarroceria() != null
                ? automotor.getTipoCarroceria().getNombre()
                : "")
        .modalidadServicio(automotor.getModalidadServicio() !=null ? automotor.getModalidadServicio().getId() :null)
        .build();
    try {

      validacionesAutomotor(informacionAutomotorDTO, automotor);

      informacionAutomotorDTO.setEstadoVehiculo(automotor.getEstado());
      ConsultarFTHConItemsVehIn consultarFTHConItemsVehIn = new ConsultarFTHConItemsVehIn();
      consultarFTHConItemsVehIn.setIdAutomotor(automotor.getNroRegistro());
      List<Long> listaItems = new ArrayList<>();
      listaItems.add(82L);
      consultarFTHConItemsVehIn.setItemsFTH(listaItems);
      ConsultarFTHIContemsOut consultarFTHIContemsOut = iFthService.consultarFTHConItemsVeh(consultarFTHConItemsVehIn);
      if (consultarFTHIContemsOut != null
          && consultarFTHIContemsOut.getItemsFTH() != null
          && !consultarFTHIContemsOut.getItemsFTH().isEmpty()) {
        informacionAutomotorDTO.setPbv(
            String.valueOf(
                Integer.parseInt(consultarFTHIContemsOut.getItemsFTH().get(0).getValor())));
      } else {
        ConsultarInfoTecnicaOut consultarInfoTecnicaOut1 = iInfoTecnicaAutomService
            .consultarInfoTecnica(automotor.getNroRegistro());
        if (consultarInfoTecnicaOut1.getPeso() != null) {
          informacionAutomotorDTO.setPbv(
              String.valueOf(consultarInfoTecnicaOut1.getPeso().intValue()));
        }
      }
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut = iInfoTecnicaAutomService
          .consultarInfoTecnica(automotor.getNroRegistro());
      if (consultarInfoTecnicaOut != null) {
        validarCapacidadEjesPeso(consultarInfoTecnicaOut, informacionAutomotorDTO);
        informacionAutomotorDTO.setConfiguracion(
            consultarInfoTecnicaOut.getConfiguracionDescripcion());
      }

      informacionAutomotorDTO = validarConsultaFth(automotor, informacionAutomotorDTO);
    } catch (Exception e) {
      log.info("Error al consultar el deatalle del vehículo.");
    }
    return informacionAutomotorDTO;
  }

  private InformacionAutomotorDTO validarCapacidadEjesPeso(ConsultarInfoTecnicaOut consultarInfoTecnicaOut,
      InformacionAutomotorDTO informacionAutomotorDTO) {

    if (consultarInfoTecnicaOut.getCapacidadCarga() != null) {
      informacionAutomotorDTO.setCapacidad(
          consultarInfoTecnicaOut.getCapacidadCarga().toString());
    }
    if (consultarInfoTecnicaOut.getEjes() != null) {
      informacionAutomotorDTO.setEjes(consultarInfoTecnicaOut.getEjes().intValue());
    }
    if (consultarInfoTecnicaOut.getPeso() != null) {
      informacionAutomotorDTO.setPbv(String.valueOf(consultarInfoTecnicaOut.getPeso()));
    }
    return informacionAutomotorDTO;
  }

  private InformacionAutomotorDTO validarConsultaFth(Automotor automotor, InformacionAutomotorDTO informacionAutomotorDTO) {
    // consulta fth chasis y carroceria
    FichaTecnicaDTO infoFichaTecnica = iFthService.consultarFthChasisYCarroceria(automotor.getNroRegistro());
    if (infoFichaTecnica != null) {

      if (infoFichaTecnica.getCarroceria() != null) {
        ConsultarFTHDTO fichaTecnica = iFthService.getInfoTecnicaByFTH(infoFichaTecnica.getCarroceria().getNumero());
        validarConfiguracionEjesPeso(informacionAutomotorDTO, fichaTecnica);
      } else {
        MensajeCargaOUT mensajeOut = iGeneralService.getConfiguracion(
            informacionAutomotorDTO.getEjes().shortValue(),
            informacionAutomotorDTO.getIdClaseVehiculo().shortValue());
        informacionAutomotorDTO.setConfiguracion(mensajeOut.getMensaje());
      }

      if (infoFichaTecnica.getChasis() != null) {
        informacionAutomotorDTO.setFthChasis(infoFichaTecnica.getChasis().getNumero());
        informacionAutomotorDTO.setTipoFthChasis(
            infoFichaTecnica.getChasis().getHomologacion().getNombre());
      }
      if (infoFichaTecnica.getCarroceria() != null) {
        informacionAutomotorDTO.setFthCarroceria(infoFichaTecnica.getCarroceria().getNumero());
      }
    }

    return informacionAutomotorDTO;
  }

  private InformacionAutomotorDTO validarConfiguracionEjesPeso(InformacionAutomotorDTO informacionAutomotorDTO,
      ConsultarFTHDTO fichaTecnica) {
    if (informacionAutomotorDTO.getConfiguracion() == null
        || informacionAutomotorDTO.getConfiguracion().isEmpty()) {
      informacionAutomotorDTO.setConfiguracion(
          fichaTecnica.getConfiguracion() != null
              && !fichaTecnica.getConfiguracion().isEmpty()
                  ? fichaTecnica.getConfiguracion()
                  : null);
    }
    if (informacionAutomotorDTO.getEjes() == null) {
      informacionAutomotorDTO.setEjes(
          fichaTecnica.getNroEjes() != null && !fichaTecnica.getNroEjes().isEmpty()
              ? Integer.parseInt(fichaTecnica.getNroEjes())
              : null);
    }
    if (informacionAutomotorDTO.getPbv() == null
        || informacionAutomotorDTO.getPbv().isEmpty()) {
      informacionAutomotorDTO.setPbv(
          fichaTecnica.getPesoBrutoVehicular() != null
              && !fichaTecnica.getPesoBrutoVehicular().isEmpty()
                  ? fichaTecnica.getPesoBrutoVehicular()
                  : null);
    }
    return informacionAutomotorDTO;
  }

  private InformacionAutomotorDTO validacionesAutomotor(InformacionAutomotorDTO informacionAutomotorDTO, Automotor automotor) {

    if (automotor.getClaseVehiculo() != null) {
      informacionAutomotorDTO.setIdClaseVehiculo(
          Long.valueOf(automotor.getClaseVehiculo().getId()));
      informacionAutomotorDTO.setClaseVehiculo(automotor.getClaseVehiculo().getNombre());
    }
    if (automotor.getTipoServicio() != null) {
      informacionAutomotorDTO.setIdTipoServicio(
          Long.valueOf(automotor.getTipoServicio().getId()));
      informacionAutomotorDTO.setTipoServicio(automotor.getTipoServicio().getNombre());
    }
    return informacionAutomotorDTO;
  }

  private MensajeCargaOUT validarTieneNormalizacionCCR(
      InformacionAutomotorDTO automotor, MensajeCargaOUT respuesta) {
    List<SolicitudNormalizacionEntity> solicitudesNormalizacion = solicitudPnvcRepository.consultarSolicitud(null, null,
        automotor.getPlaca(), null, null);
    if (solicitudesNormalizacion != null) {
      for (SolicitudNormalizacionEntity solicitudNormalizacion : solicitudesNormalizacion) {
        if ("NORMA_CCR".equals(solicitudNormalizacion.getSolicitudCiudadano().getSubTipoProceso().getCodigo())) {
          respuesta.setMensaje(
              MessageFormat.format(
                  ConstantesPmvc.PMVC_MJS_VAL_PROCESO_NORM_CCR, automotor.getNroVin()));
          return respuesta;
        }
      }
    }
    return null;
  }

  private MensajeCargaOUT validarTieneINVC(String vin, MensajeCargaOUT respuesta)
      throws ElementoNoEncontradoException {
    MensajeCargaOUT resp = iSolicitudINVCService.cantidadSolicitudesByVin(vin);
    if (!resp.isExitoso()) {
      respuesta.setMensaje(MessageFormat.format(ConstantesPmvc.PMVC_MJS_VAL_PROCESO_INVC, vin));
      return respuesta;
    }
    return null;
  }

  @Override
  public MensajeCargaOUT validacionesPlacasCanceladasReposicion(
      AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.FALSE, null);
    OutValidacionesModernizacionDTO outValidacionesModernizacionDTO = new OutValidacionesModernizacionDTO();
    try {
      respuesta.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
      respuesta.setExitoso(Boolean.FALSE);
      ComConstanteEntity ctePBV = iComConstanteService.consultarConstante(
          ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
          ConstantesKeysPmvcEnum.MINIMO_PESO_BRUTO_VEHICULAR.toString());

      respuesta = validarListaVehiculos(autorizacionRegistroInicialDTO, ctePBV);

      // Raúl Triviño: Mantis 1237: Solicitar autorización registro inicial marcación
      // tecnologías
      // limpias
      // 25. El sistema verifica que el nro. de VIN ingresado, tiene uno de los tipos
      // de combustible
      // parametrizados en el sistema para
      if (!esValidoDigitoVerificacion(autorizacionRegistroInicialDTO.getListaPropietarios())) {
        respuesta.setMensaje(
            mensajesValidacionRepository
                .findByMensajesvalCod(ConstantesPmvc.NUM_IDENT_INVALIDO)
                .getMensajesvalMsj());
        return respuesta;
      }

      // Tecnologías Limpias.
      if (!validacionTecnologiasLimpias(autorizacionRegistroInicialDTO)) {
        respuesta.setMensaje(
            MessageFormat.format(
                mensajesValidacionRepository
                    .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_TECN_LIMPIAS)
                    .getMensajesvalMsj(),
                autorizacionRegistroInicialDTO.getInformacionAutomotor().getNroVin()));
        return respuesta;
      }

      // FB -> 31 CUR0678
      if (validarBenificioCrei(autorizacionRegistroInicialDTO.getModernizacion())
          .getCodigoResultado()
          .equals(CodigoRespuestaEnum.EXITOSO.toString())) {
        // FB 32 Obtener las solicitudes asociadas con las placas recibidas para validar
        // si tiene
        // certificado precrei asociado
        MensajeCargaOUT respuestaCrei = validarCertificadoCreiExistente(autorizacionRegistroInicialDTO);
        if (respuestaCrei.getCodigoResultado().equals(CodigoRespuestaEnum.FALLIDO.toString())) {
          return respuestaCrei;
        }
        // FB -> 33 ejecutar coordinar
        List<RespuestaValidacion> respuestaValidacion = iCoordinarModernizacionService.coordinarValCreiCarga(
            autorizacionRegistroInicialDTO.getModernizacion());
        List<RespuestaValidacion> respuestaValidacionFallida = new ArrayList<>();
        for (RespuestaValidacion respuestaVal : respuestaValidacion) {
          if (respuestaVal
              .getRespuestaValidacionApiCLient()
              .getCodigoRespuesta()
              .equals(
                  CodigoRespuestaEnum.FALLIDO
                      .toString())) { // --------------- validar como llega el mensaje
            respuestaValidacionFallida.add(respuestaVal);
          }
        }
        if (!respuestaValidacionFallida.isEmpty()) {
          outValidacionesModernizacionDTO.setRespuestaValidacion(respuestaValidacionFallida);
          respuesta.setContenido(outValidacionesModernizacionDTO);
          respuesta.setMensaje(ConstantesPmvc.PMVC_MJS_VAL_FALLI_CREI);
          return respuesta;
        }
        // FIN FB 33
        // FB 35
        if (validarRequierePago(autorizacionRegistroInicialDTO.getModernizacion())) {
          outValidacionesModernizacionDTO.setRequierePago(Boolean.TRUE);
          respuesta.setContenido(outValidacionesModernizacionDTO);
          respuesta.setCodigoResultado(ConstantesPmvc.PMVC_MJS_VAL_REQUIERE_PAGO);
          respuesta.setExitoso(Boolean.TRUE);
        }
      }

      respuesta.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      respuesta.setExitoso(Boolean.TRUE);
    } catch (Exception exception) {
      log.info("Error en validacionesPlacasCanceladasReposicion ", exception);
    }
    return respuesta;
  }

  private MensajeCargaOUT validarListaVehiculos(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO,
      ComConstanteEntity ctePBV) {
    MensajeCargaOUT respuesta = new MensajeCargaOUT();
    for (InformacionAutomotorDTO automotorLista : autorizacionRegistroInicialDTO.getListaVehiculos()) {
      // FB -> 26
      if (!ConstantesPmvc.ESTADO_VEHICULO_CANCELADO.equals(automotorLista.getEstadoVehiculo())) {
        respuesta.setMensaje(
            MessageFormat.format(
                mensajesValidacionRepository
                    .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_VEH_CANCELADO_REGINI)
                    .getMensajesvalMsj(),
                automotorLista.getPlaca()));
        return respuesta;
      }
      // FB -> 27
      if (!smRaCercumvehRepository.buscarCertificado(automotorLista.getId()).isEmpty()
          || !raCercumvehFinalRepository.buscarCertificado(automotorLista.getId()).isEmpty()) {
        respuesta.setMensaje(
            MessageFormat.format(
                mensajesValidacionRepository
                    .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_AUTO_REGI_INICIAL)
                    .getMensajesvalMsj(),
                automotorLista.getPlaca()));
        return respuesta;
      }
      // FB -> 29
      BigDecimal pbv = new BigDecimal(automotorLista.getPbv());
      if (pbv.longValue() < Long.parseLong(ctePBV.getValor())) {
        respuesta.setMensaje(
            MessageFormat.format(
                mensajesValidacionRepository
                    .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_PBV_MENOR)
                    .getMensajesvalMsj(),
                automotorLista.getPlaca()));
        return respuesta;
      }
    }
    return respuesta;
  }

  @Override
  public MensajeCargaOUT consultarSoportesSolicitud(
      SolicitudModernizacionDTO solicitudModernizacion, boolean nuevo) {
    //Permite consultar los archivos adjutos parametrizados a utilizar
    // en el registro de autorizacion inicial
    List<ArchivoAdjuntoDTO> listaArchivos = new ArrayList<>();
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);

    List<AnexosAutorizacionRegistroInicialEntity> listaAnexos = anexosAutorizacionRegistroInicialRepository
        .findAllActivos();

    if (listaAnexos != null && !listaAnexos.isEmpty()) {
      for (AnexosAutorizacionRegistroInicialEntity anexoAutorizacionRegistroInicial : listaAnexos) {
        ArchivoAdjuntoDTO archivoAdjuntoDTO = ArchivoAdjuntoDTO.builder()
            .tipoAnexo(tipoAnexoToDTO(anexoAutorizacionRegistroInicial.getTipoAnexo()))
            .build();
        listaArchivos.add(archivoAdjuntoDTO);
      }
    }
    if (nuevo && solicitudModernizacion != null && solicitudModernizacion.getId() != null) {
      for (ArchivoAdjuntoDTO archivoAdjuntoDTO : listaArchivos) {
        SolicitudAutRegInicialArchivosEntity solicitudAutRegInicialArchivo = solicitudAutRegistroInicialArchivosRepository
            .consultarArchivoSolicitudYTipoAnexo(
                solicitudModernizacion.getId(), archivoAdjuntoDTO.getTipoAnexo().getId());
        if (solicitudAutRegInicialArchivo != null) {
          archivoAdjuntoDTO.setAnterior(solicitudAutRegInicialArchivo.getNombre());
          archivoAdjuntoDTO.setId(solicitudAutRegInicialArchivo.getId().intValue());
        }
      }
    }
    mensajeCargaOUT.setContenido(listaArchivos);
    mensajeCargaOUT.setExitoso(Boolean.TRUE);
    return mensajeCargaOUT;
  }

  private TipoAnexoDTO tipoAnexoToDTO(TipoAnexoSmEntity tipoAnexo) {
    return TipoAnexoDTO.builder()
        .id(tipoAnexo.getTanexoId())
        .nombre(tipoAnexo.getTanexoNombre())
        .build();
  }

  @Override
  public List<ArchivoAdjuntoDTO> consultarAnexosSolicitud(
      String tipoModernizacion,
      String tipoFTHChasis,
      Long nroId) {
    //consulta de anexos de forma paramètrica
    return modernizacionService.consultarAdjuntosSolicitud(
            CasosUsoPmvcEnum.CUR0678.toString(), nroId, tipoModernizacion, tipoFTHChasis);
  }

  @Override
  public MensajeCargaOUT consultarDatosPlacaValidada(ValidarConfiguracionDTO validarConfiguracion)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    // FA->5.21 configuracion de la placa de reposicion es menor a la del vehiculo
    // para el cual se
    // expide la autorizacion
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.FALSE, null);
    ValidarConfiguracionOut validarConfiguracionOutDTO = new ValidarConfiguracionOut();
    mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
    Automotor automotor = iAutomotorService.getByPlaca(validarConfiguracion.getPlaca());
    if (automotor != null) {
      InformacionAutomotorDTO informacionAutomotorDTO = automotorToDTO(automotor);
      if (automotor.getMotivoCancelacion() != null) {
        informacionAutomotorDTO.setMotivoCancelacion(
            motivoCancelacionRepository
                .findByNombre(automotor.getMotivoCancelacion())
                .getDescripcion());
      }
      validarConfiguracionOutDTO.setInfoAutomotor(informacionAutomotorDTO);
      // FA->1 Consulta configuracion
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut = iInfoTecnicaAutomService
          .consultarInfoTecnica(automotor.getNroRegistro());

      if (consultarInfoTecnicaOut.getEjes() != null) {
        informacionAutomotorDTO.setEjes(consultarInfoTecnicaOut.getEjes().intValue());
      }

      mensajeCargaOUT = validarDatosPlacaValidada(consultarInfoTecnicaOut, validarConfiguracion,
          validarConfiguracionOutDTO, informacionAutomotorDTO, automotor);

      // FA->12 Consultar PBV
      Integer pbv = 0;
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut1 = iInfoTecnicaAutomService
          .consultarInfoTecnica(automotor.getNroRegistro());

      // FA-> 12 setPbv
      if (consultarInfoTecnicaOut1.getPeso() != null) {
        pbv = consultarInfoTecnicaOut1.getPeso();
        informacionAutomotorDTO.setPbv(
            String.valueOf(consultarInfoTecnicaOut1.getPeso().intValue()));
      }

      // FA->13 Validar PBV
      ComConstanteEntity ctePBV = iComConstanteService.consultarConstante(
          ConstantesPmvc.GRUPO_PMVC_CON_CONSTANTE, ConstantesPmvc.MINIMO_PESO_BRUTO_VEHICULAR);

      log.info(
          ">>>>>>>>>>>>>***************************************************************************<<<<<<<<<<<<<<<<<<<<");
      log.info(">>>>>>>>>>>>>pbv c {}", ctePBV.getValor());
      log.info(">>>>>>>>>>>>>pbv veh {}", pbv);

      if (pbv.compareTo(Integer.parseInt(ctePBV.getValor())) < 0) {
        log.info(">>>>>>>>>>>>>NO PASO");
        mensajeCargaOUT.setMensaje(
            MessageFormat.format(
                mensajesValidacionRepository
                    .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_PBV_MENOR)
                    .getMensajesvalCod(),
                validarConfiguracion.getPlaca()));
        mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
        return mensajeCargaOUT;
      }
      List<String> estados = new ArrayList<>();
      estados.add("12");
      ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
      consultaSolicitudPMVCIn.setPlaca(validarConfiguracion.getPlaca());
      consultaSolicitudPMVCIn.setEstados(estados);
      SolicitudPMVCOut solModernizacion = iSolicitudPmvcService.getSolicitudPMVCPorPlaca(consultaSolicitudPMVCIn);
      if (solModernizacion != null) {
        mensajeCargaOUT.setMensaje(
            MessageFormat.format(
                ConstantesPmvc.PMVC_MJS_VAL_FALLI_MODER_ACT,
                validarConfiguracion.getPlaca(),
                validarConfiguracion.getInformacionAutomotor().getNroVin()));
        mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
        return mensajeCargaOUT;
      }
      log.info(">>>>>>>>>>>>>PASO!!");

      // FA-> Consulta propietarios
      MensajeCargaOUT listaP = consultarPropietarios(validarConfiguracion.getPlaca());
      validarConfiguracionOutDTO.setListaPropietarios((List<PropietarioDTO>) listaP.getContenido());
      mensajeCargaOUT.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeCargaOUT.setExitoso(Boolean.TRUE);
      mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
    } else {
      mensajeCargaOUT.setMensaje(
          MessageFormat.format(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_VEH_NOREGISTRADO)
                  .getMensajesvalMsj(),
              validarConfiguracion.getPlaca()));
    }
    return mensajeCargaOUT;
  }

  private MensajeCargaOUT validarDatosPlacaValidada(ConsultarInfoTecnicaOut consultarInfoTecnicaOut,
      ValidarConfiguracionDTO validarConfiguracion, ValidarConfiguracionOut validarConfiguracionOutDTO,
      InformacionAutomotorDTO informacionAutomotorDTO, Automotor automotor) {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();

    if (consultarInfoTecnicaOut == null
        || consultarInfoTecnicaOut.getConfiguracionDescripcion() == null) {
      mensajeCargaOUT.setMensaje(
          MessageFormat.format(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_CONFIGVEH_NO_REGISTRADA)
                  .getMensajesvalMsj(),
              validarConfiguracion.getPlaca()));
      mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
      return mensajeCargaOUT;
    }

    if (validarConfiguracion.getEquivalenciaConfiguracion() != null) {
      informacionAutomotorDTO.setConfiguracion(
          consultarInfoTecnicaOut.getConfiguracionDescripcion());
      if (!informacionAutomotorDTO
          .getConfiguracion()
          .equals(validarConfiguracion.getEquivalenciaConfiguracion().getConfigEquivalencia())) {
        mensajeCargaOUT.setMensaje(
            MessageFormat.format(
                mensajesValidacionRepository
                    .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_CONFIGVEH_VAL_ERROR)
                    .getMensajesvalMsj(),
                validarConfiguracion.getPlaca()));
        mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
        return mensajeCargaOUT;
      }
    }

    // FA->9 Vehiculo cancelado
    if (!ConstantesPmvc.ESTADO_VEHICULO_CANCELADO.equals(automotor.getEstado())) {
      mensajeCargaOUT.setMensaje(
          MessageFormat.format(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_VEH_CANCELADO_REGINI)
                  .getMensajesvalMsj(),
              validarConfiguracion.getPlaca()));
      mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
      return mensajeCargaOUT;
    }

    // FA->10 Valida reposicion
    if (!smRaCercumvehRepository.buscarCertificado(automotor.getNroRegistro()).isEmpty()
        || !raCercumvehFinalRepository.buscarCertificado(automotor.getNroRegistro()).isEmpty()) {
      mensajeCargaOUT.setMensaje(
          MessageFormat.format(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_AUTO_REGI_INICIAL)
                  .getMensajesvalMsj(),
              validarConfiguracion.getPlaca()));
      mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
      return mensajeCargaOUT;
    }

    // FA->11 Validar tipo servicio
    if (automotor.getTipoServicio() == null
        || validarConfiguracion.getInformacionAutomotor() == null
        || validarConfiguracion.getInformacionAutomotor().getTipoServicio() == null
        || !validarConfiguracion
            .getInformacionAutomotor()
            .getIdTipoServicio()
            .equals((long) automotor.getTipoServicio().getId())) {
      mensajeCargaOUT.setMensaje(
          MessageFormat.format(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_VAL_TIPO_SERVICIO)
                  .getMensajesvalCod(),
              validarConfiguracion.getPlaca()));
      mensajeCargaOUT.setContenido(validarConfiguracionOutDTO);
      return mensajeCargaOUT;
    }
    return mensajeCargaOUT;
  }


  @Override
  public MensajeCargaOUT validarFTHManual(
      String fthChasis, String fthManual, String claseVehiculo, Long modalidadServicio) {
    //Ajuste ingreso de la FTH carrocería por el ciudadano. La FTH se debe
    //verificar que se encuentre en estado APROBADA, que esté relacionada a la
    // ficha técnica de homologación de chasis y que la clase de vehículo de la
    // ficha técnica de carrocería sea igual a la clase de vehículo del automotor
    MensajeCargaOUT mensajeSalida = new MensajeCargaOUT(Boolean.FALSE, null);

    ConsultarFTHDTO fthObtenido = iFthService.getInfoTecnicaByFTH(fthManual);

    if (fthObtenido != null) {
      boolean validaFTH = iFthService.validarFTHCarrozadoAsociado(fthChasis, fthManual, modalidadServicio);

      // La FTH se debe verificar que se encuentre en estado APROBADA
      if (fthObtenido.getEstado() == null
          || !fthObtenido.getEstado().equals(ConstantesPmvc.FTH_APROBADO)) {
        mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
        mensajeSalida.setMensaje(ConstantesPmvc.FTH_NO_APROBADO);
        // y que la clase de vehículo de la ficha técnica de carrocería sea igual a la
        // clase de
        // vehículo del automotor
      } else if (fthObtenido.getNombreClase() == null
          || !fthObtenido.getNombreClase().equals(claseVehiculo)) {
        mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
        mensajeSalida.setMensaje(ConstantesPmvc.FTH_NO_CORRESPONDE_CLASE);
        // que esté relacionada a la ficha técnica de homologación de chasis
      } else if (validaFTH) {
        mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
        mensajeSalida.setMensaje(ConstantesPmvc.FTH_NO_CHASIS);
      } else {
        mensajeSalida.setExitoso(Boolean.TRUE);
        mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
      }
    } else {
      mensajeSalida.setFecha(FechaUtilidad.convertirDateToStringGuion(new Date()));
      mensajeSalida.setMensaje(ConstantesPmvc.FTH_NO_ENCONTRADO);
    }
    return mensajeSalida;
  }

  @Override
  public MensajeCargaOUT consultarFTH(String fthManual) {
    //Ajuste ingreso de la FTH carrocería por el ciudadano.
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    ConsultarFTHDTO consultarFTH = iFthService.getInfoTecnicaByFTH(fthManual);
    mensajeCargaOUT.setContenido(consultarFTH);
    return mensajeCargaOUT;
  }

  @Override
  public TransLiquidacionOutDTO generarCUPL(Long idSolicitud) throws ErrorGeneralException {
    TransLiquidacionOutDTO liquidacionOut = new TransLiquidacionOutDTO();
    SolicitudNormalizacionEntity solicitudEntidad =
            solicitudPnvcRepository.findBySolicitudCiudadanoId(idSolicitud);

    if (solicitudEntidad == null) {
      liquidacionOut.setMensaje("No se encontró la solicitud");
    } else {
      TransversalesLiquidacionDTO dataLiquidacion = new TransversalesLiquidacionDTO();
      try {
        dataLiquidacion.setIdAutoridad(ConstantesPmvc.ID_AUTORIDAD_RUNT);
        dataLiquidacion.setTipoConcepto(ConstantesPmvc.LIQUIDACION_TIPO_CONCEPTO_MODERNIZACION);
        dataLiquidacion.setCantConceptos(1);
        dataLiquidacion.setLstConceptos(new ArrayList<>());
        if (solicitudEntidad.getSolicitudCiudadano().getPersonaCrei() != null) {

          dataLiquidacion.setTipoDoc(
                  solicitudEntidad.getSolicitudCiudadano().getPersonaCrei().getTipoDoc());
          dataLiquidacion.setNumDoc(
                  solicitudEntidad.getSolicitudCiudadano().getPersonaCrei().getNumeroDoc());
          dataLiquidacion.setFechLiqui(new Date());
          dataLiquidacion.setLstConceptos(new ArrayList<>());
          ConceptoDto conceptoLiquidacion = new ConceptoDto();
          conceptoLiquidacion.setIdConcepto(ConstantesPmvc.LIQUIDACION_TIPO_CONCEPTO_MODERNIZACION);
          dataLiquidacion.getLstConceptos().add(conceptoLiquidacion);

          liquidacionOut = iRecaudosService.crearLiquidacion(dataLiquidacion);
          LiquidacionProcesoHQEntity liquidacion =
                  liquidacionProcesoRepository
                          .findById(Long.parseLong(liquidacionOut.getIdLiquidacion()))
                          .orElse(null);

          asociarLiquidacion(solicitudEntidad, liquidacion);
        } else {
          liquidacionOut.setMensaje("No se encontró información de la persona");
        }
      } catch (Exception ex) {
        throw new ErrorGeneralException("No es posible la generacion de liquidación");
      }
    }
    return liquidacionOut;
  }

  public void asociarLiquidacion(
          SolicitudNormalizacionEntity solicitudEntidad, LiquidacionProcesoHQEntity liquidacion) {

    TramprocliqEntity tramiteLiquidacion = new TramprocliqEntity();
    tramiteLiquidacion.setTipoProceso(
            solicitudEntidad.getSolicitudCiudadano().getTipoProceso().getId());
    tramiteLiquidacion.setSubTipoProceso(
            solicitudEntidad.getSolicitudCiudadano().getSubTipoProceso().getId());
    tramiteLiquidacion.setIdTramite(liquidacion.getId());
    tramprocliqRepository.save(tramiteLiquidacion);

    LiquidacionCiudadanoEntity liquidacionCiudadano = new LiquidacionCiudadanoEntity();
    liquidacionCiudadano.setLiquidacionProcesoHQ(liquidacion);
    liquidacionCiudadano.setLqprocesosEstado(ConstantesPmvc.SOLCIU_PENDIENTE_PAGO);
    liquidacionCiudadano.setLqprocesosFechreg(new Date());
    liquidacionCiudadano.setLqprocesosVigenpago(liquidacion.getFechaVigenciaPago());
    liquidacionCiudadano.setLqprocesosValorIva(new BigDecimal(0));
    liquidacionCiudadano.setLqprocesosValorunt(liquidacion.getValor());
    liquidacionCiudadano.setSolicitudProcesoCiudadano(solicitudEntidad.getSolicitudCiudadano());
    liquidacionCiudadanoRepository.save(liquidacionCiudadano);
  }

  private boolean esValidoDigitoVerificacion(List<PropietarioDTO> listaPropietarios) {
    if (listaPropietarios != null) {
      for (PropietarioDTO propietario : listaPropietarios) {
        if ("N".equals(propietario.getTipoDocod()) && propietario.getNumDoc().length() > 9) {
          return false;
        }
      }
    }
    return true;
  }

  private boolean validacionTecnologiasLimpias(
      AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    boolean esTecnologiaLimpia = (autorizacionRegistroInicialDTO != null
        && autorizacionRegistroInicialDTO.getTecnologiasLimpias() != null
        && autorizacionRegistroInicialDTO
            .getTecnologiasLimpias()
            .equals(TecnologiasLimpiasEnum.BOOLEANO_TIENE_TECNOLOGIAS_LIMPIAS.getValor()));

    if (esTecnologiaLimpia) {
      TipoCombustibleDTO tipoCombustibleVehiculo = iTipoCombustibleService.obtenerTipoCombustiblePorVIN(
          String.valueOf(autorizacionRegistroInicialDTO.getInformacionAutomotor().getId()));
      return (tipoCombustibleVehiculo != null
          && tipoCombustibleVehiculo
              .getTecnologiaLimpia()
              .equals(TecnologiasLimpiasEnum.TIENE_TECNOLOGIAS_LIMPIAS.getValor()));
    }
    return true;
  }

  private MensajeCargaOUT validarBenificioCrei(Long idSolicitud) {
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.FALSE, null);
    respuesta.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
    respuesta.setMensaje("El vehiculo no cuenta con el beneficio de crei");
    SolicitudModernizacionEntity solicitudModernizacionEntity = iSolicitudModernizacion.getById(idSolicitud);
    if (solicitudModernizacionEntity.getIdMarcaCrei().equals(ConstantesPMVCLibrary.MARCA_CREI)) {
      respuesta.setExitoso(Boolean.TRUE);
      respuesta.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      respuesta.setMensaje("El vehiculo cuenta con el beneficio de crei");
      return respuesta;
    }
    return respuesta;
  }

  public boolean validarRequierePago(Long idSolicitud) throws ElementoNoEncontradoException {
    //validar si la solicitud requiere pago de modernizacion
    SolicitudProcesoCiudadanoEntity solicitudVal = iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
    SubTipoProcesoEntity subTipoProceso = iSubTipoProcesoService.obtenerPorId(solicitudVal.getSubTipoProceso().getId());
    return subTipoProceso != null
        && ConstantesPmvc.REQUIERE_PAGO.equals(subTipoProceso.getRequierePago());
  }

  public MensajeCargaOUT validarCertificadoCreiExistente(
      AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    //Metodo para validar si existen certificaciones crei asociada a la solicitud
    //obtenida de la placa ingresada por el usuario.
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.TRUE, null);
    respuesta.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    for (InformacionAutomotorDTO auto : autorizacionRegistroInicialDTO.getListaVehiculos()) {
      List<String> estados = new ArrayList<>();
      estados.add("12");
      ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
      consultaSolicitudPMVCIn.setPlaca(auto.getPlaca());
      consultaSolicitudPMVCIn.setEstados(estados);
      SolicitudPMVCOut solModernizacion = iSolicitudPmvcService.getSolicitudPMVCPorPlaca(consultaSolicitudPMVCIn);
      if (solModernizacion != null) {
        Long idSolicitud = solModernizacion.getIdSolicitud();
        // FB -> 32
        if (solicitudPmvcRepository.validarPrecreiAsociado(idSolicitud) != null) {
          respuesta.setExitoso(Boolean.FALSE);
          respuesta.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
          respuesta.setMensaje(
              MessageFormat.format(
                  ConstantesPmvc.PMVC_MJS_VAL_FALLI_PRECREI,
                  auto.getPlaca(),
                  autorizacionRegistroInicialDTO.getInformacionAutomotor().getNroVin()));
          return respuesta;
        }
      }
    }
    return respuesta;
  }

  private MensajeCargaOUT asociarVehiculosRegistroInicial(
      AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO)
      throws Exception {
    //cambia de estado los vehiculos usados para repocision para modernizacion.
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.FALSE, null);
    SolicitudProcesoCiudadanoEntity solicitudVal = iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(
        autorizacionRegistroInicialDTO.getSolicitud());
    for (InformacionAutomotorDTO auto : autorizacionRegistroInicialDTO.getListaVehiculos()) {
      List<SolicitudProcesoCiudadanoEntity> solicitud = iSolicitudCiudadanoService
          .getSolicitudesCiudadanasByPlaca(auto.getPlaca());
      if (solicitud.size() == 1
          && auto.isIngresado()
          && !solicitudVal.getPlaca().equals(auto.getPlaca())) {
        Long idSolicitud = solicitud.get(0).getId();
        // ---------------------------------------- CUR01112 --------------------------
        cambiarEstadoSolicitud(
            idSolicitud,
            EstadosCodigosModernizacionEnum.ASOCIADO.getCodigo(),
            null);
        respuesta.setExitoso(Boolean.TRUE);
        respuesta.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      }
    }
    return respuesta;
  }

  private void establecerTipoProceso(
      SolicitudModernizacionEntity solicitudModernizacion, SmRaCercumreqEntity certCumpRequisitos)
      throws NumberFormatException {
    if (solicitudModernizacion
        .getSolicitudProcesoCiudadano()
        .getSubTipoProceso()
        .getCodigo()
        .equals("DESINTF_REPOSC_RECON")) {
      certCumpRequisitos.setProcesoPMVC(Short.parseShort("1"));
    } else if (solicitudModernizacion
        .getSolicitudProcesoCiudadano()
        .getSubTipoProceso()
        .getCodigo()
        .equals("DESINTF_REPO")) {
      certCumpRequisitos.setProcesoPMVC((Short.parseShort("2")));
    } else if (solicitudModernizacion
        .getSolicitudProcesoCiudadano()
        .getSubTipoProceso()
        .getCodigo()
        .equals("RECON_ECO_CON_TRM_SOAT")
        || solicitudModernizacion
            .getSolicitudProcesoCiudadano()
            .getSubTipoProceso()
            .getCodigo()
            .equals("RECON_ECO_SIN_TRM_SOAT")) {
      certCumpRequisitos.setProcesoPMVC((Short.parseShort("9")));
    } else if (solicitudModernizacion
        .getSolicitudProcesoCiudadano()
        .getSubTipoProceso()
        .getCodigo()
        .equals("DESINTF_DESTR_PERD_ACC")) {
      certCumpRequisitos.setProcesoPMVC(Short.parseShort("5"));
    } else if (solicitudModernizacion
        .getSolicitudProcesoCiudadano()
        .getSubTipoProceso()
        .getCodigo()
        .equals("DESINTF_DESTR_PERD")) {
      certCumpRequisitos.setProcesoPMVC(Short.parseShort("6"));
    } else if (solicitudModernizacion
        .getSolicitudProcesoCiudadano()
        .getSubTipoProceso()
        .getCodigo()
        .equals("REPO_HURTO")) {
      certCumpRequisitos.setProcesoPMVC(Short.parseShort("4"));
    }
  }

  private void registrarPropietarios(
      List<PropietarioDTO> listaPropietarios, SmRaCercumreqEntity certCumpRequisitos) {
    if (listaPropietarios != null) {
      for (PropietarioDTO propietarioDTO : listaPropietarios) {
        SmRaPolcauproEntity polcaupro = new SmRaPolcauproEntity();
        polcaupro.setIdpersona(propietarioDTO.getId());
        polcaupro.setPolcauproCercumreqIdregdoc(certCumpRequisitos);
        smRaPolcauproRepository.save(polcaupro);
      }
    }
  }

  private boolean guardarArchivosAdjuntos(
      List<ArchivoAdjuntoDTO> listaArchivos,
      final SolicitudModernizacionEntity solicitudModernizacion) {
    boolean exitoso = true;

    try {
      String urlBase = iComConstanteService.consultarConstante(ConstantesPmvc.GRUPO_SERVICIOS_CIUD,
          ConstantesPmvc.CONSTANTE_PMVC_FILE_SYSTEM).getValor();
      StringBuilder path = new StringBuilder();
      path.append(urlBase).append(ConstantesPmvc.validarPathSistemaOperativo())
          .append(solicitudModernizacion.getSolicitudProcesoCiudadano().getId().toString());
      path.append(ConstantesPmvc.validarPathSistemaOperativo()).append(ConstantesPmvc.FOLDER_AUT_REG_INICIAL);
      path.append(ConstantesPmvc.validarPathSistemaOperativo());

      for (ArchivoAdjuntoDTO archivoAdjunto : listaArchivos) {
        boolean crear = true;

        // Raùl Triviño: Ajustes para incluir parametrización de anexos: Se agrega
        // validaciòn
        // para que no entre a grabar archivos parametricos que no se han cargado
        if (archivoAdjunto.getId() != null) {
          if (archivoAdjunto.isEliminar()) {
            exitoso = validarActualizacionArchivoAdjunto(archivoAdjunto);
          } else {
            crear = false;
          }
        } else if (archivoAdjunto.isOpcional() && archivoAdjunto.getDocumento() == null) {
          crear = false;
        }// End Raúl Triviño

        if (crear) {
          DocumentosIn documentosIn = getDocumentosIn(archivoAdjunto, path);
          iDocumentoService.guardarDocumento(documentosIn);

          int index = archivoAdjunto.getNombre().indexOf(".");
          SolicitudAutRegInicialArchivosEntity solicitudAutRegInicialArchivos = new SolicitudAutRegInicialArchivosEntity();
          solicitudAutRegInicialArchivos.setAnexoAutorizacionRegistroInicial(archivoAdjunto.getTipoAnexo().getId());
          solicitudAutRegInicialArchivos.setEstado(EstadoArchivosSolicitudEnum.ACTUALES.getCodigo());
          solicitudAutRegInicialArchivos.setExtension(archivoAdjunto.getNombre().substring(index,
                  archivoAdjunto.getNombre().length()));
          solicitudAutRegInicialArchivos.setNombre(archivoAdjunto.getNombre());
          String pathFinal = path.toString() + ConstantesPmvc.validarPathSistemaOperativo()
              + archivoAdjunto.getNombre();
          solicitudAutRegInicialArchivos.setPath(pathFinal);
          solicitudAutRegInicialArchivos.setSolicitudModernizacionEntity(solicitudModernizacion);
          solicitudAutRegistroInicialArchivosRepository.save(solicitudAutRegInicialArchivos);
        }
      }
    } catch (Exception e) {
      exitoso = false;
      log.info("Error al guardar los archivos adjuntos, error  {}", e.getMessage());
    }
    return exitoso;
  }

  private DocumentosIn getDocumentosIn(ArchivoAdjuntoDTO archivoAdjuntoDTO, StringBuilder path) {
    DocumentosIn documentosIn = new DocumentosIn();
    documentosIn.setArchivoBase64(archivoAdjuntoDTO.getDocumento());
    documentosIn.setNombreArchivo(archivoAdjuntoDTO.getNombre());
    documentosIn.setPath(path.toString());
    return documentosIn;
  }

  private boolean validarActualizacionArchivoAdjunto(ArchivoAdjuntoDTO archivoAdjuntoDTO){
    Optional<SolicitudAutRegInicialArchivosEntity> archivo = solicitudAutRegistroInicialArchivosRepository.findById(archivoAdjuntoDTO.getId().longValue());
    boolean exitoso = Boolean.FALSE;
    if (archivo.isPresent()) {
      archivo.get().setEstado(EstadoArchivosSolicitudEnum.ANTERIORES.getCodigo());
      solicitudAutRegistroInicialArchivosRepository.save(archivo.get());
      exitoso = Boolean.TRUE;
    }
    return exitoso;
  }

  private void cambiarEstadoSolicitud(
      final Long idSolicitud,
      final String CodigoEstado,
      String mensaje)
      throws Exception {
    try {
      CambioEstadoPMVCIn cambioEstadoPMVCIn = new CambioEstadoPMVCIn();
      cambioEstadoPMVCIn.setCodigoEstado(CodigoEstado);
      cambioEstadoPMVCIn.setIdSolicitud(idSolicitud);
      cambioEstadoPMVCIn.setDescripcion(mensaje);
      cambioEstadoPMVCIn.setIdUsuario(informacionUsuario.getNumDocUsuario());
      iCambiarEstadoService.cambiarEstado(cambioEstadoPMVCIn);
    } catch (Exception e) {
      log.info(
          "Error al cambiar el estado de la solicitud, error {} {}",
          idSolicitud, e.getMessage() );
      throw e;
    }
  }

  private void cambiarEstadoSolicitudAsociada(
      AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    //Metodo para validar que, si la solicitud relacionada se encuentra en estado
    // ASOCIADO cambie de estado a REGISTRO INICIAL.
    try {
      SolicitudProcesoCiudadanoEntity solicitudVal = iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(
          autorizacionRegistroInicialDTO.getSolicitud());
      for (InformacionAutomotorDTO auto : autorizacionRegistroInicialDTO.getListaVehiculos()) {
        SolicitudProcesoCiudadanoEntity solicitud = solicitudProcesoCiudadanoRepository.buscarPorPlaca(auto.getPlaca());
        if (solicitud != null
            && auto.isIngresado()
            && !solicitudVal.getPlaca().equals(auto.getPlaca())) {
          Long idSolicitud = solicitud.getId();
          log.info("=== SOLICITUD === {}", idSolicitud.intValue());
          Optional<SolicitudModernizacionEntity> solicitudModernizacion = solicitudModernizacionRepository
              .findById(idSolicitud);
          log.info(
              "=== ESTADO SOLICITUD === {}",
              solicitudModernizacion.get().getEstadoModernizacion().getEstadoNombre());
          int estado = solicitudModernizacion.get().getEstadoModernizacion().getEstadoId();
          int idSubtipoProceso = Math.toIntExact(
              solicitudModernizacion
                  .get()
                  .getSolicitudProcesoCiudadano()
                  .getSubTipoProceso()
                  .getId());
          // Se valida que el estado de la solicitud de modernización sea ASOCIADO y que
          // pertenezca
          // a los subtipos de reposición
          if (estado == 15
              && (idSubtipoProceso == 1 || idSubtipoProceso == 2 || idSubtipoProceso == 3)) {
            cambiarEstadoSolicitud(
                idSolicitud,
                EstadosCodigosModernizacionEnum.REGISTRO_INICIAL.getCodigo(),
                null);
          }
        }
      }
    } catch (Exception e) {
      log.info("=== ERROR cambiarEstadoSolicitudAsociada === ", e);
    }
  }
}
