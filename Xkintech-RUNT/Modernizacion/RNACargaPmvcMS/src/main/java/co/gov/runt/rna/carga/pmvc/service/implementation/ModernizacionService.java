package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.dto.api.ConsultarFTHDTO;
import co.gov.runt.rna.carga.automotor.dto.api.FichaTecnicaDTO;
import co.gov.runt.rna.carga.automotor.dto.api.Propietario;
import co.gov.runt.rna.carga.automotor.dto.api.TipoFTHDTO;
import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHConItemsVehIn;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.fth.ItemFTH;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.enums.EstadoFthEnum;
import co.gov.runt.rna.carga.automotor.jpa.repository.AutomotorRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.SmRaCercumreqRepository;
import co.gov.runt.rna.carga.automotor.mapper.api.AutomotorMapper;
import co.gov.runt.rna.carga.automotor.service.IAutomotorService;
import co.gov.runt.rna.carga.automotor.service.IFthService;
import co.gov.runt.rna.carga.automotor.service.IInfoTecnicaAutomService;
import co.gov.runt.rna.carga.automotor.service.IPropietarioService;
import co.gov.runt.rna.carga.automotor.utilities.ConstantesAutomotor;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.dto.ArchivoAdjuntoDTO;
import co.gov.runt.rna.carga.pmvc.dto.CertificadoCumplimientoDTO;
import co.gov.runt.rna.carga.pmvc.dto.CertificadoCumplimientoPropietarioDTO;
import co.gov.runt.rna.carga.pmvc.dto.InfoRegistrarIncentivoOut;
import co.gov.runt.rna.carga.pmvc.dto.InfoSolicitudModernizacionDTO;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.rna.carga.pmvc.dto.PropietarioDTO;
import co.gov.runt.rna.carga.pmvc.dto.SolicitudModernizacionDTO;
import co.gov.runt.rna.carga.pmvc.dto.TipoAnexoDTO;
import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.pmvc.enums.EstadosCodigosModernizacionEnum;
import co.gov.runt.rna.carga.pmvc.jpa.repository.*;
import co.gov.runt.rna.carga.pmvc.library.dto.LogEstadoDocIn;
import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.library.enums.CasosUsoPmvcEnum;
import co.gov.runt.rna.carga.pmvc.library.enums.EstadosNombrePostulacionEnum;
import co.gov.runt.rna.carga.pmvc.library.enums.EtapasProcesoEnum;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.pmvc.library.mapper.SubTipoProcesoMapper;
import co.gov.runt.rna.carga.pmvc.library.service.IDocumentoPmvcService;
import co.gov.runt.rna.carga.pmvc.library.service.INotificacionModernizacionService;
import co.gov.runt.rna.carga.pmvc.library.service.IUtilitariosPmvcService;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.pmvc.mapper.*;
import co.gov.runt.rna.carga.pmvc.service.*;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.dto.*;
import co.gov.runt.rna.carga.utilidades.enums.*;
import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.*;
import co.gov.runt.rna.carga.utilidades.mapper.ComentarioMTMapper;
import co.gov.runt.rna.carga.utilidades.service.*;
import co.gov.runt.rna.carga.utilidades.utilities.UtilitiesPersona;
import co.gov.runt.rna.carga.utilidades.utilities.ConstantesUtilidad;
import co.gov.runt.rna.carga.validador.api.service.IValidacionPmvcService;
import co.gov.runt.rnf.captcha.service.ISimpleCaptcha;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import java.math.BigDecimal;
import java.text.MessageFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/**
 * Clase que implementa las funcionalidades de la interfaz IModernizacionService
 *
 * @author Cindy Hernandez
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModernizacionService implements IModernizacionService {

  private final IFthService iFthService;
  private final BancoMapper bancoMapper;
  private final IDijinService iDijinService;
  private final ISimpleCaptcha iSimpleCaptcha;
  private final BancoRepository bancoRepository;
  private final IPersonaService iPersonaService;
  private final AutomotorMapper automotorMapper;
  private final TipoCuentaMapper tipoCuentaMapper;
  private final AnexosRepository anexosRepository;
  private final LogProcesoMapper logProcesoMapper;
  private final EmpresaRepository empresaRepository;
  private final IAutomotorService iAutomotorService;
  private final IDocumentoService iDocumentoService;
  private final ILogProcesoService logProcesoService;
  private final InformacionUsuario informacionUsuario;
  private final ComentarioMTMapper comentarioMTMapper;
  private final IPropietarioService propietarioService;
  private final TipoIdentRepository tipoIdentRepository;
  private final LocatarioRepository locatarioRepository;
  private final MunicipioRepository municipioRepository;
  private final AutomotorRepository automotorRepository;
  private final IComConstanteService iComConstanteService;
  private final IComentarioMTService iComentarioMTService;
  private final SubTipoProcesoMapper subTipoProcesoMapper;
  private final TipoCuentaRepository tipoCuentaRepository;
  private final IDocumentoPmvcService iDocumentoPmvcService;
  private final TipoProcesoRepository tipoProcesoRepository;
  private final DepartamentoRepository departamentoRepository;
  private final IValidacionPmvcService iValidacionPmvcService;
  private final PostulacionHQRepository postulacionHQRepository;
  private final IUtilitariosPmvcService iUtilitariosPmvcService;
  private final SmRaCercumreqRepository smRaCercumreqRepository;
  private final IPersonaCiudadanoService personaCiudadanoService;
  private final IInfoTecnicaAutomService iInfoTecnicaAutomService;
  private final SubTipoProcesoRepository subTipoProcesoRepository;
  private final IMensajesValidacionService iMensajesValidacionService;
  private final PersonaCiudadanoRepository personaCiudadanoRepository;
  private final PropietarioEntityRepository propietarioEntityRepository;
  private final MotivoCancelacionRepository motivoCancelacionRepository;
  private final AutoridadTransitoRepository autoridadTransitoRepository;
  private final MensajesValidacionRepository mensajesValidacionRepository;
  private final ICambioEstadoSolicitudService iCambioEstadoSolicitudService;
  private final EstadoModernizacionRepository estadoModernizacionRepository;
  private final CertificadoCumplimientoMapper certificadoCumplimientoMapper;
  private final ISolicitudModernizacionService iSolicitudModernizacionService;
  private final DatosVehModernizacionRepository datosVehModernizacionRepository;
  private final ICertificadoDesintFisicaService iCertificadoDesintFisicaService;
  private final ArchivosModernizacionRepository archivosModernizacionRepository;
  private final IDevolverReconocimientoAsignado iDevolverReconocimientoAsignado;
  private final SolicitudModernizacionRepository solicitudModernizacionRepository;
  private final INotificacionModernizacionService iNotificacionModernizacionService;
  private final CertificadoDesintFisicaRepository certificadoDesintFisicaRepository;
  private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  private final CertificadoCumplimientoAutomotorMapper certificadoCumplimientoAutomotorMapper;
  private final CertificadoCumplimientoPropietarioMapper certificadoCumplimientoPropietarioMapper;
  private final SolicitudAutRegistroInicialArchivosRepository solicitudAutRegistroInicialArchivosRepository;

  @Override
  public ValidacionModernizacionOut validarInformacionSolicitud(SolicitudModernizacionDTO solicitudModernizacion)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    log.info(" ==================================== MODERNIZACION VALIDACIONES {} ====================================",
        solicitudModernizacion.getPlaca());

    ValidacionModernizacionOut mensajeOut = new ValidacionModernizacionOut();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeOut.setAlerta(false);
    solicitudModernizacion.setPlaca(solicitudModernizacion.getPlaca().toUpperCase().trim());

    // valida el captcha
    ValidacionModernizacionOut mensajeOut1 = validarCpatcha(solicitudModernizacion, mensajeOut);
    if (mensajeOut1 != null)
      return mensajeOut1;

    String placa;
    boolean valido = true;

    // FB->3 Validacion de campos
    if (!validarCamposObligatorios(mensajeOut, solicitudModernizacion)) {
      return mensajeOut;
    }

    placa = solicitudModernizacion.getPlaca().toUpperCase();
    // FB->5 Consultando el vehiculo por placa
    Automotor automotor = iAutomotorService.getByPlaca(placa);

    if (automotor != null) {
      if (automotor.getEstaRepuesto() == null || "N".equals(automotor.getEstaRepuesto())) {
        if (validacionesSolicitudDet(valido, mensajeOut, automotor, solicitudModernizacion)) {
          return mensajeOut;
        }
        // Raúl Triviño: Adiciòn lògica regla validación de persona jurìdica
        if (this.validacionPersonaJuridica()) {
          mensajeOut.setMensaje(
              iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_PERS_JURIDICA_SIN_REP_LEGAL));
          mensajeOut.setAlerta(true);
        }

      } else if (solicitudModernizacion.getTpostulacion().getCodigo().equals(SubtiposProcesoPmvcEnum.REPO_HURTO.getId())) {
        mensajeOut.setMensaje(MessageFormat.format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_VEH_REPORTADO_REPUESTO_HURTO), placa));
      } else {
        mensajeOut.setMensaje(MessageFormat
            .format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_VEH_REPORTADO), placa));
      }

    } else {
      // El vehiculo no esta registrado
      mensajeOut.setMensaje(MessageFormat
          .format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_VEH_NOREGISTRADO), placa));
    }

    return mensajeOut;
  }

  private ValidacionModernizacionOut validarCpatcha(SolicitudModernizacionDTO solicitudModernizacion,
      ValidacionModernizacionOut mensajeOut) throws ElementoNoEncontradoException {
    if (solicitudModernizacion.getCaptcha() == null
        || !iSimpleCaptcha.validarSimpleCaptcha(solicitudModernizacion.getCaptcha())) {
      mensajeOut.setExitoso(Boolean.FALSE);
      mensajeOut.setDescripcionRespuesta(ConstantesPmvc.RE_CAPTCHA_INVALIDO);
      return mensajeOut;
    }
    return null;
  }

  private boolean validarCamposObligatorios(ValidacionModernizacionOut mensajeOut,
      final SolicitudModernizacionDTO solicitudModernizacion) {
    boolean valido = true;
    StringBuilder validaciones = new StringBuilder();
    validaciones.append("<ul>");
    if (solicitudModernizacion.getTpostulacion() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_TIPO).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (solicitudModernizacion.getPlaca() == null || solicitudModernizacion.getPlaca().isEmpty()) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_PLACA).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (!solicitudModernizacion.isTerminos()) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_TERMINOS)
          .append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (solicitudModernizacion.isLeasing()) {
      if (solicitudModernizacion.getTdoc() == null) {
        validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_TDOC_LEASING)
            .append(ConstantesPmvc.CERRAR_LIST_ITEM);
        valido = false;
      }
      if (solicitudModernizacion.getNdoc() == null) {
        validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_NDOC_LEASING)
            .append(ConstantesPmvc.CERRAR_LIST_ITEM);
        valido = false;
      }
    }
    validaciones.append(ConstantesPmvc.CERRAR_U_LIST_ITEM);
    if (!valido) {
      mensajeOut.setMensaje(validaciones.toString());
    }
    return valido;
  }

  private boolean validacionesSolicitudDet(boolean valido, ValidacionModernizacionOut mensajeOut, Automotor automotor, final SolicitudModernizacionDTO solicitudModernizacion) throws ElementoNoEncontradoException, ErrorGeneralException {
    valido = validarEstadoVehiculoYSolicitudExistes(valido, mensajeOut, automotor, solicitudModernizacion);
    log.info("** CUR0571 >> validarEstadoVehiculoYSolicitudExistes >> {}", valido);
    if (!valido) {
      return true;
    }
    valido = validarPropietariosVehiculo(valido, mensajeOut, automotor, solicitudModernizacion);
    log.info("** CUR0571 >> validarPropietariosVehiculo >> {}", valido);
    if (!valido) {
      return true;
    }
    valido = validarClaseYCarrocerias(valido, automotor, mensajeOut);
    log.info("** CUR0571 >> validarClaseYCarrocerias >> {}", valido);
    if (!valido) {
      return true;
    }
    //F.A.->5.16 Tipo de modernización es Reposición por hurto
    if (solicitudModernizacion.getTpostulacion().getCodigo().equals(SubtiposProcesoPmvcEnum.REPO_HURTO.getId())) {
      mensajeOut.setMensaje(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_TIPO_MODERNIZACION));
    }

    //Validacion de RTM y SOAT
    MensajeCargaOUT mensajeRTM = iValidacionPmvcService.validarVigenciaRTM(solicitudModernizacion.getTpostulacion().getCodigo(), solicitudModernizacion.getPlaca());
    MensajeCargaOUT mensajeSOAT = iValidacionPmvcService.validarVigenciaSOAT(solicitudModernizacion.getTpostulacion().getCodigo(), solicitudModernizacion.getPlaca());

    if (validacionRTMSOAT(mensajeOut, mensajeRTM, mensajeSOAT, solicitudModernizacion)) return true;

    //Ajuste complementario Mantis 405 para validar tiempo de antiguedad en las solicitudes con reconocimiento economico
    if (validarTiempoAntiguedad(mensajeOut, automotor, solicitudModernizacion)) return true;

    //consular la info del vehiculo
    InfoSolicitudModernizacionDTO infoSolicitudModernizacionDTO = consultarInfoParaSolicitud(solicitudModernizacion, automotor);
    String configuracion = infoSolicitudModernizacionDTO.getAutomotor().getConfiguracion();
    if (configuracion == null || configuracion.isEmpty()) {
      mensajeOut.setMensaje(ConstantesPmvc.PMVC_MJS_CONFIG_NO_VAL);
      return true;
    }
    log.info("** CUR0571 >> ValidacionesIniciales OK {}", solicitudModernizacion.getPlaca());
    mensajeOut.setExitoso(Boolean.TRUE);
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
    mensajeOut.setNota(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_INFO_VALIDACIONES));
    infoSolicitudModernizacionDTO.setRequiereFecha(requiereValidarTipoModernizacion(solicitudModernizacion.getTpostulacion()));

    //Raúl Triviño: Validaciòn y asignación de variables de tecnoligías limpias
    if (solicitudModernizacion.getTpostulacion().getCodigo().equals(SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId())) {
      infoSolicitudModernizacionDTO.setTecnologiaLimpia(solicitudModernizacion.isTecnologiasLimpias());
    }
    //End Raúl Triviño

    //Inclusión de la validación de que el representante legal se encuentre activo
    //5.30.	El sistema valida que la persona jurídica autenticada tiene representante legal y se encuentra en estado activo.
    //5.31.	El sistema genera un mensaje en pantalla indicando: “No cuenta con un representante legal válido o registrado en el RUNT”.
    if (!this.validarRepresentanteLegalActivo(valido)) {
      mensajeOut.setMensaje(ConstantesPmvc.PMVC_MSJ_PERS_JURIDICA_NO_ACTIVA);
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
      return true;
    }
    mensajeOut.setInfoSolicitudModernizacion(infoSolicitudModernizacionDTO);
    return false;
  }

  private boolean validarEstadoVehiculoYSolicitudExistes(boolean valido, ValidacionModernizacionOut mensajeOut,
      Automotor automotor, SolicitudModernizacionDTO solicitudModernizacion) throws ElementoNoEncontradoException {
    //Validaciones FB->5 a FB->7 y sus alternos
    if (valido) {
      valido = false;
      String placa = automotor.getPlaca();
      // F.A.->5.16 Tipo de modernización es Reposición por hurto
      // Se valida tipo de postulacion por HURTO y estado del vehiculo CANCELADO
      Map<String, Object> validarTipoPostulacion = validarEstadoVehiculo(solicitudModernizacion);
      boolean hurto = (boolean) validarTipoPostulacion.get("hurto");
      String estadosPMVCVeh = (String) validarTipoPostulacion.get("estadosPMVCVeh");

      if ((!hurto && estadosPMVCVeh.contains(automotor.getEstado()))
          || (hurto && automotor.getEstado().equals(ConstantesPmvc.ESTADO_VEHICULO_CANCELADO)
              && automotor.getMotivoCancelacion().equals("REPOSICION_HURTO"))) {
        // FB->6 Modalidad de CARGA
        return validarModalidadCarga(placa, mensajeOut, automotor);
      } else {
        if (hurto) {
          mensajeOut.setMensaje(ConstantesPmvc.PMVC_MSJ_VEHICULO_NO_CANCELADO);
        } else {
          // FA->5.4. Vehículo no registrado en el sistema RUNT en el estado o estados
          // parametrizados para PMVC
          mensajeOut.setMensaje(MessageFormat.format(
              iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_ESTADO_VH_VS_PARAMETRO), placa,
              estadosPMVCVeh));
        }
      }
    }
    return valido;
  }

  private boolean validarModalidadCarga(String placa, ValidacionModernizacionOut mensajeOut, Automotor automotor)
      throws ElementoNoEncontradoException {
    if (automotor.getModalidadServicio() != null && automotor.getModalidadServicio().getId() == 2) {
      // FB->7 Validar postulacion modernizacion
      return validarPostulaciones(placa, mensajeOut, automotor);
    } else {
      // FA->5.5 NO es de carga
      mensajeOut.setMensaje(MessageFormat
          .format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_ESTADO_VH_CARGA), placa));
    }
    return false;
  }

  private Map<String, Object> validarEstadoVehiculo(SolicitudModernizacionDTO solicitudModernizacion)
      throws ElementoNoEncontradoException {
    Map<String, Object> resultado = new HashMap<>();
    String estadosPMVCVeh = null;
    boolean hurto = true;

    if (!solicitudModernizacion.getTpostulacion().getCodigo().equals(SubtiposProcesoPmvcEnum.REPO_HURTO.getId())) {
      hurto = false;
      // FB->5 Se valida el estado del vehiculo vs los parametrizado
      estadosPMVCVeh = iComConstanteService.consultarConstanteValor(ConstantesPmvc.GRUPO_SERVICIOS_CIUD,
          ConstantesPmvc.CONSTANTE_ESTADOS_VAL_VEH_MODERNIZACION);
    }

    resultado.put("estadosPMVCVeh", estadosPMVCVeh);
    resultado.put("hurto", hurto);
    return resultado;
  }

  private boolean validarPostulaciones(String placa, ValidacionModernizacionOut mensajeOut, Automotor automotor)
      throws ElementoNoEncontradoException {
    Integer numreg = solicitudModernizacionRepository.cantidadSolicitudesEnProceso(placa);
    List<String> estadosPostulacion = Arrays.asList(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre(),
        EstadosSolicitudPmvcEnum.APROBADA.getNombre(), EstadosSolicitudPmvcEnum.DISPONIBILIDAD_EXISTENTE.getNombre());
    Integer numhq = postulacionHQRepository.validarPostulacionesHqRegistradasConteo(automotor.getNroRegistro(),
        estadosPostulacion);
    Integer numcer = certificadoDesintFisicaRepository.validarCertificadoDesintegracion(automotor.getNroRegistro());

    log.info(" >> validarEstadoVehiculoYSolicitudExistes {0} - SolModer : {1} - PostHq :{2} - CertDesin: {3}",
        new Object[] { placa, numreg, numhq, numcer });

    if (numreg == 0 && numhq == 0 && numcer == 0) {
      return true;
    } else {
      if (numreg > 0) {
        mensajeOut.setMensaje(MessageFormat
            .format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_ESTADO_SOLICITUD), placa));
      } else if (numhq > 0) {
        mensajeOut.setMensaje(MessageFormat
            .format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_SOLICITUD_HQ), placa));
      } else if (numcer > 0) {
        mensajeOut.setMensaje(MessageFormat
            .format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_SOLICITUD_CERTDESING), placa));
      }
      return false;
    }
  }

  public boolean validacionRTMSOAT(ValidacionModernizacionOut mensajeOut, MensajeCargaOUT mensajeRTM,
      MensajeCargaOUT mensajeSOAT, SolicitudModernizacionDTO solicitudModernizacion)
      throws ElementoNoEncontradoException {

    if (mensajeSOAT.isExitoso() && mensajeRTM.isExitoso()) {
      if (solicitudModernizacion.getTpostulacion().getCodigo().equals(ConstantesPmvc.RECON_ECO_SIN_TRM_SOAT)) {
        String nombreConRTMSOAT = subTipoProcesoRepository.consultarPorCodigo(ConstantesPmvc.RECON_ECO_CON_TRM_SOAT)
            .getNombre();
        String nombreSinRTMSOAT = subTipoProcesoRepository.consultarPorCodigo(ConstantesPmvc.RECON_ECO_SIN_TRM_SOAT)
            .getNombre();
        mensajeOut.setMensaje(
            MessageFormat.format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_TIPO_MODERNIZACION),
                nombreConRTMSOAT, nombreSinRTMSOAT));
        mensajeOut.setAlerta(true);
      }
    } else {
      // valida por caso tipo de solicitud
      if (solicitudModernizacion.getTpostulacion().getCodigo().equals(ConstantesPmvc.RECON_ECO_CON_TRM_SOAT)
          || solicitudModernizacion.getTpostulacion().getCodigo().equals("DESINTF_REPOSC_RECON")) {
        // La solicitud no pasa las validaciones iniciales
        StringBuilder msjRespuesta = new StringBuilder();
        msjRespuesta.append("Fallo debido a:<br>");
        msjRespuesta.append("<ul>");
        if (!mensajeSOAT.isExitoso()) {
          // FA->5.12
          log.info("FA->5.12 Validacion de SOAT Fallida, {}", mensajeSOAT.getMensaje());
          msjRespuesta.append("<li>");
          msjRespuesta.append(
              MessageFormat.format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_AMPARO_SOAT),
                  solicitudModernizacion.getPlaca()));
          msjRespuesta.append(ConstantesPmvc.CERRAR_LIST_ITEM);
        }
        if (!mensajeRTM.isExitoso()) {
          // FA->5.12
          log.info("FA->5.12 Validacion de RTM Fallida, {}", mensajeRTM.getMensaje());
          msjRespuesta.append("<li>");
          msjRespuesta
              .append(MessageFormat.format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_AMPARO_RTM),
                  solicitudModernizacion.getPlaca()));
          msjRespuesta.append(ConstantesPmvc.CERRAR_LIST_ITEM);
        }
        msjRespuesta.append(ConstantesPmvc.CERRAR_U_LIST_ITEM);
        mensajeOut.setMensaje(msjRespuesta.toString());
        return true;
      }
    }
    return false;
  }

  private boolean validarTiempoAntiguedad(ValidacionModernizacionOut mensajeOut, Automotor automotor,
      SolicitudModernizacionDTO solicitudModernizacion) throws ElementoNoEncontradoException {
      boolean validacion = Boolean.FALSE;
    if ((solicitudModernizacion.getTpostulacion().getCodigo().equals(ConstantesPmvc.RECON_ECO_CON_TRM_SOAT)
            || solicitudModernizacion.getTpostulacion().getCodigo().equals("DESINTF_REPOSC_RECON")
            || solicitudModernizacion.getTpostulacion().getCodigo().equals(ConstantesPmvc.RECON_ECO_SIN_TRM_SOAT))
            && validarAntiguedad(automotor)) {
      mensajeOut.setMensaje(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_DIAS_ANTIGUEDAD));
        validacion = Boolean.TRUE;
    }
    return validacion;
  }

  private boolean validarAntiguedad(Automotor automotor) throws ElementoNoEncontradoException {
    ComConstanteEntity constante = iComConstanteService.consultarConstante(ConstantesPmvc.GRUPO_PMVC_CON_CONSTANTE, ConstantesPmvc.ANTIGUEDAD_VEHICULO_POSTULACION);
    if (constante != null) {
      int numeroDiasMatricula = FechaUtilidad.diferenciaDeDosFechasEnDias(new Date(), FechaUtilidad.convertirStringToDate(automotor.getFechaRegistro()));
      log.info("días antiguedad vehiculo {}", numeroDiasMatricula);
      return numeroDiasMatricula < Integer.parseInt(constante.getValor());
    }
    return false;
  }

  private InfoSolicitudModernizacionDTO consultarInfoParaSolicitud(
      final SolicitudModernizacionDTO solicitudModernizacion, final Automotor automotor) {

    InfoSolicitudModernizacionDTO infoSolicitudModernizacionDTO = InfoSolicitudModernizacionDTO.builder()
        .placa(automotor.getPlaca())
        .build();

    // Raùl Triviño: Ajustes para incluir parametrización de anexos: Se cambia el
    // mètodo de consultar ajuntos debido a que ahora se debe leer la
    // parametrizaciòn de la tabla de anexos
    infoSolicitudModernizacionDTO.setListaAnexos(consultarAdjuntosSolicitud(CasosUsoPmvcEnum.CUR0571.toString(), null,
        solicitudModernizacion.getTpostulacion().getCodigo(), null));

    // Se consulta la infor basica
    List<PersonaCiudadanoEntity> ciudadano = personaCiudadanoRepository
        .findByTipoDocAndNumeroDoc(informacionUsuario.getTipoDocUsuario(), informacionUsuario.getNumDocUsuario());
    if (ciudadano != null) {
      infoSolicitudModernizacionDTO.setCel(ciudadano.get(0).getCelular());
      if (ciudadano.get(0).getDepartamento() != null) {
        Optional<DepartamentoEntity> departamento = departamentoRepository
            .findById(Long.valueOf(ciudadano.get(0).getDepartamento()));
        infoSolicitudModernizacionDTO.setDepartamento(departamento.map(DepartamentoEntity::getNombre).orElse(""));

      }
      if (ciudadano.get(0).getMunicipio() != null) {
        Optional<MunicipioEntity> municipio = municipioRepository
            .findById(Long.valueOf(ciudadano.get(0).getMunicipio()));
        infoSolicitudModernizacionDTO.setMunicipio(municipio.map(MunicipioEntity::getNombre).orElse(""));
      }
      infoSolicitudModernizacionDTO.setDireccion(ciudadano.get(0).getDireccion());
      infoSolicitudModernizacionDTO.setEmail(ciudadano.get(0).getEmail());

      String nombreCiudadano = "";
      if ("N".equals(informacionUsuario.getTipoDocUsuario())) {

        EmpresaEntity empresa = empresaRepository.buscarEmpresaPrincipalPorNit(informacionUsuario.getNumDocUsuario());
        if (empresa != null) {
          nombreCiudadano = empresa.getEmpresaRazosocia();
        }
      } else {
        nombreCiudadano = UtilitiesPersona.construirNombreCompleto(ciudadano.get(0).getPrimerNombre(),
            ciudadano.get(0).getSegundoNombre(),
            ciudadano.get(0).getPrimerApellido(),
            ciudadano.get(0).getSegundoApellido());
      }

      infoSolicitudModernizacionDTO.setNombres(nombreCiudadano);
      infoSolicitudModernizacionDTO.setNumeroDocumento(informacionUsuario.getNumDocUsuario());
      infoSolicitudModernizacionDTO.setTel(ciudadano.get(0).getTelefono());

      Optional<TipoIdentEntity> tipoIdentEntity = tipoIdentRepository.findById(informacionUsuario.getTipoDocUsuario());
      infoSolicitudModernizacionDTO.setTipoDocumento(tipoIdentEntity.map(TipoIdentEntity::getNombre).orElse(""));

      infoSolicitudModernizacionDTO.setTipoModernizacion(solicitudModernizacion.getTpostulacion());
      infoSolicitudModernizacionDTO
          .setTipoPersona(informacionUsuario.getTipoDocUsuario().equals("N") ? TiposPersonaEnum.JURIDICA.getValor()
              : TiposPersonaEnum.NATURAL.getValor());
    }

    // Se consulta la informacion del vehiculo
    setInformacionAutomotorDTO(automotor, infoSolicitudModernizacionDTO);

    return infoSolicitudModernizacionDTO;
  }

  private void setInformacionAutomotorDTO(Automotor automotor,
      InfoSolicitudModernizacionDTO infoSolicitudModernizacionDTO) {
    try {
      InformacionAutomotorDTO informacionAutomotorDTO = InformacionAutomotorDTO.builder()
          .id(automotor.getNroRegistro())
          .placa(automotor.getPlaca())
          .marca(automotor.getMarca() != null ? automotor.getMarca().getNombre() : "")
          .linea(automotor.getLinea() != null ? automotor.getLinea().getNombre() : "")
          .claseVehiculo(automotor.getClaseVehiculo() != null ? automotor.getClaseVehiculo().getNombre() : "")
          .color(automotor.getColor() != null ? automotor.getColor().getColorPrimario() : "")
          .tipoServicio(automotor.getTipoServicio() != null ? automotor.getTipoServicio().getNombre() : "")
          .build();

      informacionAutomotorDTO.setModelo(BigDecimal.valueOf(automotor.getModelo()));

      AutoridadTransitoHQEntity autoridadTransitoHQ = autoridadTransitoRepository
          .findByAutotransIdauttra(automotor.getIdAutoridad());
      informacionAutomotorDTO
          .setOrganismo(autoridadTransitoHQ != null ? autoridadTransitoHQ.getEmpresa().getEmpresaRazosocia() : null);

      informacionAutomotorDTO.setNroChasis(automotor.getAutomotorNrochasis());
      informacionAutomotorDTO.setNroSerie(automotor.getNroSerie());
      informacionAutomotorDTO.setNroMotor(automotor.getNroMotor());
      informacionAutomotorDTO.setNroVin(automotor.getIdVehicularUnicoInternacional());
      informacionAutomotorDTO
          .setTipoCarroceria(automotor.getTipoCarroceria() != null ? automotor.getTipoCarroceria().getNombre() : "");

      ConsultarInfoTecnicaOut consultarInfoTecnicaOut = iInfoTecnicaAutomService
          .getInfoTecnicaByPlaca(automotor.getPlaca());
      if (consultarInfoTecnicaOut != null) {
        informacionAutomotorDTO
            .setEjes(consultarInfoTecnicaOut.getEjes() != null ? consultarInfoTecnicaOut.getEjes().intValue() : null);
        informacionAutomotorDTO.setConfiguracion(consultarInfoTecnicaOut.getConfiguracionDescripcion());
      }

      ConsultarFTHConItemsVehIn consultarFTHConItemsVehIn = new ConsultarFTHConItemsVehIn();
      consultarFTHConItemsVehIn.setIdAutomotor(automotor.getNroRegistro());
      consultarFTHConItemsVehIn.setItemsFTH(List.of(82L));

      ConsultarFTHIContemsOut consultarFTHIContemsOut = iFthService.consultarFTHConItemsVeh(consultarFTHConItemsVehIn);
      setPbvAutomotor(automotor, consultarFTHIContemsOut, informacionAutomotorDTO);

      infoSolicitudModernizacionDTO.setAutomotor(informacionAutomotorDTO);
    } catch (Exception e) {
      log.info("Error al consultar el desatalle del vehículo y la solicitud, {}", e.getMessage());
    }
  }

  private void setPbvAutomotor(Automotor automotor, ConsultarFTHIContemsOut consultarFTHIContemsOut,
      InformacionAutomotorDTO informacionAutomotorDTO) throws ErrorGeneralException {
    if (consultarFTHIContemsOut != null && !consultarFTHIContemsOut.getItemsFTH().isEmpty()
        && consultarFTHIContemsOut.getItemsFTH() != null) {
      for (ItemFTH itemFTH : consultarFTHIContemsOut.getItemsFTH()) {
        if (itemFTH.getValor() != null && !itemFTH.getValor().equals(" ") && itemFTH.getValor().length() > 0) {
          informacionAutomotorDTO.setPbv(String.valueOf(Integer.parseInt(itemFTH.getValor())));
        }
      }
    } else {
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut1 = iInfoTecnicaAutomService
          .consultarInfoTecnica(automotor.getNroRegistro());
      if (consultarInfoTecnicaOut1.getPeso() != null) {
        informacionAutomotorDTO.setPbv(String.valueOf(consultarInfoTecnicaOut1.getPeso().intValue()));
      }
    }
  }

  private boolean validacionPersonaJuridica() {
    String tipoPersona = "";

    tipoPersona = (informacionUsuario.getTipoDocUsuario().equals(ConstantesUtilidad.NIT)
        ? TiposPersonaEnum.JURIDICA.getValor()
        : TiposPersonaEnum.NATURAL.getValor());
    // 4.El sistema identifica que el solicitante NO es persona jurídica
    if (tipoPersona.equals(TiposPersonaEnum.JURIDICA.getValor())) {
      // 5.30 - 1. El sistema valida que los datos ingresados en los campos tipo y
      // numero de documento descritos en los campos de entrada Datos básicos,
      // corresponden con el representante legal de esa empresa y que se encuentra en
      // estado activo.
      List<RepresentanteLegalDTO> repLegal = iPersonaService.obtenerRepresentanteLegalPorPersona(
          informacionUsuario.getNumDocUsuario(), informacionUsuario.getTipoDocUsuario());
      return (repLegal == null || repLegal.isEmpty());
    } else {
      return false;
    }
  }

  public boolean validarRepresentanteLegalActivo(boolean valido) {
    //Inclusiòn de la validación del paso 5.30.Solicitante es persona jurídica
    if (valido && (informacionUsuario.getTipoDocUsuario().equals(ConstantesUtilidad.NIT))) {
      List<RepresentanteLegalDTO> representante = iPersonaService.obtenerRepresentanteLegalPorPersona(
          informacionUsuario.getNumDocUsuario(), informacionUsuario.getTipoDocUsuario());
      valido = representante != null && !representante.isEmpty();
    }
    return valido;
  }

  private boolean requiereValidarTipoModernizacion(SubTipoProcesoDTO subTipoProcesoDTO) {
    //validar el tipo de modernizacion para activar el campo de fecha de los hechos
    if (subTipoProcesoDTO.getCodigo().equals(SubtiposProcesoPmvcEnum.DESINTF_DESTR_PERD_ACC.getId())
            || subTipoProcesoDTO.getCodigo().equals(SubtiposProcesoPmvcEnum.DESINTF_DESTR_PERD.getId())) {
      return true;
    } else return subTipoProcesoDTO.getCodigo().equals(SubtiposProcesoPmvcEnum.REPO_HURTO.getId());
  }

  private boolean validarPropietariosVehiculo(boolean valido, ValidacionModernizacionOut mensajeOut,
      Automotor automotor, SolicitudModernizacionDTO solicitudModernizacion) throws ElementoNoEncontradoException {
    if (valido) {
      //valido  = false;TOODO: CTAFUR volver activar
      PropietarioEntity propietarioLeasing = null;
      // FB->7 Consulta propietarios
      List<PropietarioEntity> listaPropietarios = propietarioEntityRepository
          .getByAutomotor(automotor.getNroRegistro());

      if (listaPropietarios != null && !listaPropietarios.isEmpty()) {
        // Se valida que el solicitante sea un propietario
        // TOODO: CTAFUR volver a migrar for. se inactiva para QA
        valido = validarPropietarioActivos(valido, mensajeOut, listaPropietarios);

        valido = validarPropietarioLeasing(valido, mensajeOut, solicitudModernizacion, listaPropietarios,
            propietarioLeasing);
      }
    }
    return valido;
  }

  private boolean validarPropietarioActivos(boolean valido, ValidacionModernizacionOut mensajeOut,
      List<PropietarioEntity> listaPropietarios) throws ElementoNoEncontradoException {
    if (valido) {
      // FB->8 Validacion de todos los propietarios activos
      for (PropietarioEntity propietario : listaPropietarios) {
        if (!EstadosPersonaEnum.ACTIVA.getCodigo().equals(propietario.getPersonaHQEntidad().getEstado())) {
          valido = false;
          // FA->5.7 Algunos de los propietarios no se encuentran activos para el vehículo
          mensajeOut.setMensaje(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_PROPIETARIO_ACTIVO));
          break;
        }
      }
    } else {
      // FA->5.6 Solicitante no es propietario
      mensajeOut.setMensaje(
          MessageFormat.format(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_PROPIETARIO_SOLICITUD),
              informacionUsuario.getTipoDocUsuario() + " " + informacionUsuario.getNumDocUsuario()));
    }
    return valido;
  }

  private boolean validarPropietarioLeasing(boolean valido, ValidacionModernizacionOut mensajeOut,
      SolicitudModernizacionDTO solicitudModernizacion, List<PropietarioEntity> listaPropietarios,
      PropietarioEntity propietarioLeasing) throws ElementoNoEncontradoException {
    //Valida los propietarios Activos
    if (valido) {
      // FB->9 Valida si el propietario es leasing
      if (buscarPropietarioLeasing(listaPropietarios) != null) {
        mensajeOut.setLeasing(true);
        valido = false;
      }
      // FB->9 Reenvio solicitud, se consulta los locatarios
      if (solicitudModernizacion.isLeasing()) {
        valido = validarLocatarios(solicitudModernizacion, listaPropietarios, propietarioLeasing, mensajeOut);
      }
    }
    return valido;
  }

  private PropietarioEntity buscarPropietarioLeasing(List<PropietarioEntity> listaPropietarios) {
    for (PropietarioEntity propietario : listaPropietarios) {
      if (propietario.getTipoPropiedadEntidad().getId() == 3) {
        return propietario;
      }
    }
    return null;
  }

  private boolean validarLocatarios(SolicitudModernizacionDTO solicitudModernizacion,
      List<PropietarioEntity> listaPropietarios, PropietarioEntity propietarioLeasing,
      ValidacionModernizacionOut mensajeOut) throws ElementoNoEncontradoException {
    // FB->9 Reenvio solicitud, se consulta los locatarios
    if (iComConstanteService.consultarConstanteValor(ConstantesPmvc.GRUPO_SERVICIOS_CIUD,
        ConstantesPmvc.CONSTANTE_PMVC_VAL_LOCATARIO_MODERNIZACION).equals("S")) {
      for (PropietarioEntity propietario : listaPropietarios) {
        if (propietario.getPersonaHQEntidad().getPersonaNrodocume().equals(solicitudModernizacion.getNdoc())
            && propietario.getPersonaHQEntidad().getTipoIdentEntidad().getId().equals(solicitudModernizacion.getTdoc())
            && propietario.getTipoPropiedadEntidad().getId() == 3) {
          return true;
        }
      }

      if (propietarioLeasing != null) {
        Integer contador = locatarioRepository.validarPersonaLocatario(propietarioLeasing.getId(),
            informacionUsuario.getTipoDocUsuario(), informacionUsuario.getNumDocUsuario());
        return contador > 0;
      } else {
        // FA->5.9. Propietario no es locatario
        mensajeOut.setMensaje(iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_VAL_PROPIETARIO_LOCATARIO));
      }
    } else {
      // FA->5.11 Validacion constante apagada
      return true;
    }
    return false;
  }

  private boolean validarClaseYCarrocerias(boolean valido, Automotor automotor, ValidacionModernizacionOut mensajeOut)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    if (valido) {
      MensajeCargaOUT validacionClaseCarga = iAutomotorService.validarClaseCarga(automotor.getClaseVehiculo().getId());
      if (validacionClaseCarga.isExitoso()) {
        Integer carroceria = automotor.getTipoCarroceria().getId();
        validacionClaseCarga = iAutomotorService.consultarCarroceriaRestringida(carroceria, ConstantesPmvc.GENERAL,
            new Date());
        if (validacionClaseCarga.isExitoso()) {
          mensajeOut.setMensaje(MessageFormat.format(
              iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_TIPO_CARROCERIA_NO_AUTORIZADA),
              automotor.getPlaca()));
          valido = false;
        }
      } else {
        mensajeOut.setMensaje(MessageFormat.format(
            iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_CLASE_VEHICULO_DIFERENTE_CARGA),
            automotor.getPlaca()));
        valido = false;
      }
    }
    return valido;
  }

  @Override
  public ValidacionModernizacionOut consultarInformacionSolicitudXId(final Long id)
      throws ElementoNoEncontradoException {
    ValidacionModernizacionOut validacionModernizacionOut = new ValidacionModernizacionOut();
    validacionModernizacionOut.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
    SolicitudModernizacionEntity solicitudModernizacionEntity = solicitudModernizacionRepository.consultarSolicitud(id);

    if (solicitudModernizacionEntity != null) {
      validacionModernizacionOut.setExitoso(Boolean.TRUE);
      validacionModernizacionOut.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      validacionModernizacionOut.setInfoSolicitudModernizacion(
          consultarInfoParaSolicitudRegistrada(solicitudModernizacionEntity));
      validacionModernizacionOut.setNota(
          mensajesValidacionRepository
              .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_INFO_VALIDACIONES)
              .getMensajesvalMsj());
    } else {
      validacionModernizacionOut.setDescripcionRespuesta(
          MessageFormat.format(
              mensajesValidacionRepository
                  .findByMensajesvalCod(ConstantesPmvc.PMVC_MJS_BUSCAR_SOLICITUD_ERROR)
                  .getMensajesvalMsj(),
              id));
    }
    return validacionModernizacionOut;
  }

  private InfoSolicitudModernizacionDTO consultarInfoParaSolicitudRegistrada(
      final SolicitudModernizacionEntity solicitudModernizacion)
      throws ElementoNoEncontradoException {
    //obtiene el detalle de una solicitud de modernizacion

    AutomotorEntity automotor = automotorRepository.findByPlaca(
        solicitudModernizacion.getSolicitudProcesoCiudadano().getPlaca());

    InfoSolicitudModernizacionDTO infoSolicitudModernizacionDTO = InfoSolicitudModernizacionDTO.builder()
        .id(solicitudModernizacion.getSmodercargId())
        .placa(automotor.getPlaca())
        .valorModernizacion(solicitudModernizacion.getValorReconocimiento())
        .build();

    // Raùl Triviño: 01-11-2019 Mantis 1186: Ajuste para poder tener en ecuenta la
    // fehca dehechos de hurto al momento de grabar
    if (solicitudModernizacion.getFechaHechos() != null) {
      infoSolicitudModernizacionDTO.setFechaHechos(
          FechaUtilidad.convertirDateToString(solicitudModernizacion.getFechaHechos()));
    }

    // End Raùl Triviño 01-11-2019
    infoSolicitudModernizacionDTO.setListaAnexos(
        consultarAdjuntosSolicitud(CasosUsoPmvcEnum.CUR0571.toString(),
            solicitudModernizacion.getSmodercargId(),
            solicitudModernizacion.getSolicitudProcesoCiudadano().getSubTipoProceso().getCodigo(),
            null));

    // Consulta estado anterior:
    List<LogProcesoDTO> listaProcesos = obtenerLogProcesos(
        solicitudModernizacion.getSolicitudProcesoCiudadano().getId());
    if (listaProcesos != null && !listaProcesos.isEmpty()) {
      infoSolicitudModernizacionDTO.setNombreEstadoAnterior(listaProcesos.get(1).getEstado());
    }
    // Se consulta la informacion basica
    List<PersonaCiudadanoEntity> ciudadano = personaCiudadanoRepository.findByTipoDocAndNumeroDoc(
        informacionUsuario.getTipoDocUsuario(), informacionUsuario.getNumDocUsuario());
    buscarInformacioCuidadanoVacio(
        solicitudModernizacion, ciudadano, infoSolicitudModernizacionDTO);

    // Se consulta la informacion del vehiculo
    consultarInformacionVehiculo(automotor, infoSolicitudModernizacionDTO);
    return infoSolicitudModernizacionDTO;
  }

  private void buscarInformacioCuidadanoVacio(
      SolicitudModernizacionEntity solicitudModernizacion,
      List<PersonaCiudadanoEntity> ciudadano,
      InfoSolicitudModernizacionDTO infoSolicitudModernizacionDTO) {
    if (ciudadano != null) {
      infoSolicitudModernizacionDTO.setCel(ciudadano.get(0).getCelular());
      if (ciudadano.get(0).getDepartamento() != null) {
        Optional<DepartamentoEntity> departamentoOptional = departamentoRepository
            .findById(Long.valueOf(ciudadano.get(0).getDepartamento()));
        departamentoOptional.ifPresent(
            departamento -> infoSolicitudModernizacionDTO.setDepartamento(departamento.getNombre()));
      }
      if (ciudadano.get(0).getMunicipio() != null) {
        Optional<MunicipioEntity> municipioOptional = municipioRepository
            .findById(Long.valueOf(ciudadano.get(0).getMunicipio()));
        municipioOptional.ifPresent(
            municipio -> infoSolicitudModernizacionDTO.setMunicipio(municipio.getNombre()));
      }
      infoSolicitudModernizacionDTO.setDireccion(ciudadano.get(0).getDireccion());
      infoSolicitudModernizacionDTO.setEmail(ciudadano.get(0).getEmail());

      String nombreCiudadano = UtilitiesPersona.construirNombreCompleto(
          ciudadano.get(0).getPrimerNombre(),
          ciudadano.get(0).getSegundoNombre(),
          ciudadano.get(0).getPrimerApellido(),
          ciudadano.get(0).getSegundoApellido());
      infoSolicitudModernizacionDTO.setNombres(nombreCiudadano);
      infoSolicitudModernizacionDTO.setNumeroDocumento(informacionUsuario.getNumDocUsuario());
      infoSolicitudModernizacionDTO.setTel(ciudadano.get(0).getTelefono());
      Optional<TipoIdentEntity> tipoIdentEntity = tipoIdentRepository.findById(informacionUsuario.getTipoDocUsuario());
      infoSolicitudModernizacionDTO.setTipoDocumento(tipoIdentEntity.map(TipoIdentEntity::getNombre).orElse(""));
      infoSolicitudModernizacionDTO.setTipoModernizacion(
          subTipoProcesoMapper.mapToDto(
              solicitudModernizacion.getSolicitudProcesoCiudadano().getSubTipoProceso()));
      infoSolicitudModernizacionDTO.setTipoPersona(
          String.valueOf(
              informacionUsuario.getTipoDocUsuario().equals("N")
                  ? TiposPersonaEnum.JURIDICA.getValor()
                  : TiposPersonaEnum.NATURAL.getValor()));
    }
  }

  private void consultarInformacionVehiculo(
      AutomotorEntity automotor, InfoSolicitudModernizacionDTO infoSolicitudModernizacionDTO) {
    try {
      log.info("inicio consultar Informacion Vehiculo");
      InformacionAutomotorDTO informacionAutomotorDTO = InformacionAutomotorDTO.builder()
          .id(automotor.getNroRegistro())
          .placa(automotor.getPlaca())
          .marca(automotor.getMarca() != null ? automotor.getMarca().getNombre() : "")
          .linea(automotor.getLinea() != null ? automotor.getLinea().getNombre() : "")
          .claseVehiculo(
              automotor.getClaseVehiculo() != null
                  ? automotor.getClaseVehiculo().getNombre()
                  : "")
          .color(automotor.getColor() != null ? automotor.getColor().getColorPrimario() : "")
          .tipoServicio(
              automotor.getTipoServicio() != null
                  ? automotor.getTipoServicio().getNombre()
                  : "")
          .build();

      informacionAutomotorDTO.setModelo(BigDecimal.valueOf(automotor.getModelo()));
      if (automotor.getMotivoCancelacion() != null) {
        informacionAutomotorDTO.setMotivoCancelacion(
            motivoCancelacionRepository
                .findByNombre(automotor.getMotivoCancelacion())
                .getDescripcion());
      }

      AutoridadTransitoHQEntity autoridadTransitoHQ = autoridadTransitoRepository
          .findByAutotransIdauttra(automotor.getIdAutoridad());
      if (autoridadTransitoHQ != null) {
        informacionAutomotorDTO.setOrganismo(
            autoridadTransitoHQ.getEmpresa().getEmpresaRazosocia());
      }
      informacionAutomotorDTO.setNroChasis(automotor.getAutomotorNrochasis());
      informacionAutomotorDTO.setNroSerie(automotor.getNroSerie());
      informacionAutomotorDTO.setNroMotor(automotor.getNroMotor());
      informacionAutomotorDTO.setNroVin(automotor.getIdVehicularUnicoInternacional());
      informacionAutomotorDTO.setTipoCarroceria(
          automotor.getTipoCarroceria() != null ? automotor.getTipoCarroceria().getNombre() : "");
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut = iInfoTecnicaAutomService
          .getInfoTecnicaByPlaca(automotor.getPlaca());
      if (consultarInfoTecnicaOut != null) {
        informacionAutomotorDTO.setEjes(consultarInfoTecnicaOut.getEjes().intValue());
        informacionAutomotorDTO.setConfiguracion(
            consultarInfoTecnicaOut.getConfiguracionDescripcion());
      }

      ConsultarFTHConItemsVehIn consultarFTHConItemsVehIn = new ConsultarFTHConItemsVehIn();
      consultarFTHConItemsVehIn.setIdAutomotor(automotor.getNroRegistro());
      consultarFTHConItemsVehIn.setItemsFTH(List.of(82L));
      ConsultarFTHIContemsOut consultarFTHIContemsOut = iFthService.consultarFTHConItemsVeh(consultarFTHConItemsVehIn);
      if (consultarFTHIContemsOut != null
          && !consultarFTHIContemsOut.getItemsFTH().isEmpty()
          && consultarFTHIContemsOut.getItemsFTH() != null) {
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

      consultarInformacionFichaTecnica(automotor, informacionAutomotorDTO);
      infoSolicitudModernizacionDTO.setAutomotor(informacionAutomotorDTO);
    } catch (Exception e) {
      log.info("Error al consultar el desatalle del vehículo y la solicitud");
    }
  }

  private void consultarInformacionFichaTecnica(
      AutomotorEntity automotor, InformacionAutomotorDTO informacionAutomotorDTO) {
    log.info("inicio consultar Informacion ficha tecnica");
    FichaTecnicaDTO infoFichaTecnica = iFthService.consultarFthChasisYCarroceria(automotor.getNroRegistro());
    if (infoFichaTecnica != null) {
      consultaInformacionCarroceria(informacionAutomotorDTO, infoFichaTecnica);
    }
    if ((infoFichaTecnica != null ? infoFichaTecnica.getChasis() : null) != null) {
      informacionAutomotorDTO.setFthChasis(infoFichaTecnica.getChasis().getNumero());
    }
    if ((infoFichaTecnica != null ? infoFichaTecnica.getCarroceria() : null) != null) {
      informacionAutomotorDTO.setFthCarroceria(infoFichaTecnica.getCarroceria().getNumero());
    }
  }

  private void consultaInformacionCarroceria(
      InformacionAutomotorDTO informacionAutomotorDTO, FichaTecnicaDTO infoFichaTecnica) {
    log.info("inicio consultar Informacion ficha tecnica carroceria");
    if (infoFichaTecnica.getCarroceria() != null) {
      ConsultarFTHDTO fichaTecnica = iFthService.getInfoTecnicaByFTH(infoFichaTecnica.getCarroceria().getNumero());
      if (informacionAutomotorDTO.getConfiguracion() == null
          || informacionAutomotorDTO.getConfiguracion().isEmpty()) {
        informacionAutomotorDTO.setConfiguracion(
            fichaTecnica.getConfiguracion() != null && !"".equals(fichaTecnica.getConfiguracion())
                ? fichaTecnica.getConfiguracion()
                : null);
      }
      asignarInformacionEjesAndPbv(informacionAutomotorDTO, fichaTecnica);
    }
  }

  private void asignarInformacionEjesAndPbv(
      InformacionAutomotorDTO informacionAutomotorDTO, ConsultarFTHDTO fichaTecnica) {
    log.info("inicio asignar informacion de ejes y pbv");
    if (informacionAutomotorDTO.getEjes() == null) {
      informacionAutomotorDTO.setEjes(
          fichaTecnica.getNroEjes() != null && !"".equals(fichaTecnica.getNroEjes())
              ? Integer.parseInt(fichaTecnica.getNroEjes())
              : null);
    }
    if (informacionAutomotorDTO.getPbv() == null || informacionAutomotorDTO.getPbv().isEmpty()) {
      informacionAutomotorDTO.setPbv(
          fichaTecnica.getPesoBrutoVehicular() != null
              && !"".equals(fichaTecnica.getPesoBrutoVehicular())
                  ? fichaTecnica.getPesoBrutoVehicular()
                  : null);
    }
  }

  public List<ArchivoAdjuntoDTO> consultarAdjuntosSolicitud(
      String nombrePantalla,
      Long idSolicitudGuardada,
      String tipoModernizacion,
      String tipoFTHChasis) {
    //leer la configuración de los anexos de acuerdo a la tabla
    //   * parametrizable
    List<ArchivoAdjuntoDTO> listaAnexosFinal = new ArrayList<>();
    List<AnexosEntity> listaAnexos = anexosRepository.consultarAnexosByPantallaAndTipoPersonaAndTipoModerniza(
        nombrePantalla,
            String.valueOf((informacionUsuario.getTipoDocUsuario().equals("N")
                    ? TiposPersonaEnum.JURIDICA.getValor()
                : TiposPersonaEnum.NATURAL.getValor())),
        tipoModernizacion);

    listaAnexos.forEach(
        anexo -> {
          ArchivoAdjuntoDTO anexoAux = ArchivoAdjuntoDTO.builder()
              .opcional(anexo.getAnexosOpcional().equals(ConstantesPmvc.OPCIONAL))
              .pedirPorPropietario(
                  anexo
                      .getAnexosPedirPorPropietario()
                      .equals(ConstantesPmvc.PEDIR_POR_PROPIETARIOS))
              .tamano(anexo.getAnexosTamano())
              .extension(anexo.getAnexosExtension())
              .msjInformativo(anexo.getAnexosMsjInformativo())
              .cantidad(anexo.getAnexosCantidad())
              .fth(anexo.getAnexosFTH())
              .leasing(anexo.getAnexosLeasing())
              .build();
          TipoAnexoDTO tipoAnexo = TipoAnexoDTO.builder()
              .id(Long.valueOf(anexo.getAnexosId().toString()))
              .nombre(
                  anexoAux.isOpcional()
                      ? anexo.getAnexosNombre()
                      : anexo.getAnexosNombre() + " *")
              .build();
          anexoAux.setTipoAnexo(tipoAnexo);
          anexoAux = cargarArchivosGrabados(idSolicitudGuardada, anexoAux, nombrePantalla);
          if (anexoAux.getFth() == null) {
            listaAnexosFinal.add(anexoAux);
          } else if (anexoAux.getFth().equals(EstadoFthEnum.CARROZADO.getNombre())
              && ConstantesPmvc.VEHICULO_CARROZADO.equals(tipoFTHChasis)) {
            asignarDatosListaAnexos(listaAnexosFinal, anexoAux);
          } else if (anexoAux.getFth().equals(EstadoFthEnum.CHASIS.getNombre())
              && ConstantesAutomotor.CHASIS.equals(tipoFTHChasis)) {
            asignarDatosListaAnexos(listaAnexosFinal, anexoAux);
          }
        });
    return listaAnexosFinal;
  }

  private void asignarDatosListaAnexos(
      List<ArchivoAdjuntoDTO> listaAnexosFinal, ArchivoAdjuntoDTO anexoAux) {
    listaAnexosFinal.add(anexoAux);
  }

  private ArchivoAdjuntoDTO cargarArchivosGrabados(
      Long idSolicitud, ArchivoAdjuntoDTO anexoAux, String nombrePantalla) {
    ArchivosModernizacionEntity archivosModernizacion;
    if (idSolicitud != null) {
      if (nombrePantalla.equals(CasosUsoPmvcEnum.CUR0571.toString())) {
        archivosModernizacion = archivosModernizacionRepository.archivosSolicitudTipoProceso(
            idSolicitud, anexoAux.getTipoAnexo().getId().intValue());

        if (archivosModernizacion != null) {
          anexoAux.setAnterior(archivosModernizacion.getNombreArchivo());
          anexoAux.setId(archivosModernizacion.getId().intValue());
          anexoAux.setNombre(archivosModernizacion.getNombreArchivo());
        }
      } else if (nombrePantalla.equals(CasosUsoPmvcEnum.CUR0678.toString())) {
        SolicitudAutRegInicialArchivosEntity archivosRegInicial = solicitudAutRegistroInicialArchivosRepository
            .consultarArchivoSolicitudYTipoAnexo(
                idSolicitud, anexoAux.getTipoAnexo().getId());
        if (archivosRegInicial != null) {
          anexoAux.setAnterior(archivosRegInicial.getNombre());
          anexoAux.setId(archivosRegInicial.getId().intValue());
          anexoAux.setNombre(archivosRegInicial.getNombre());
        }
      }
    }
    return anexoAux;
  }

  @Override
  public List<LogProcesoDTO> obtenerLogProcesos(Long idSolicitud)
      throws ElementoNoEncontradoException {
    //informacion para ver historial de solicitudes de
    //modernizacion en mistramites
    List<LogProcesoDTO> historial = iSolicitudModernizacionService.obtenerHistorialSolicitud(idSolicitud);
    if (historial == null) {
      return new ArrayList<>();
    }
    for (int i = historial.size() - 1; i >= 0; i--) {
      if (historial.get(i).getEstado().equals(" ") || historial.get(i).getEstado().isEmpty()) {
        historial.remove(i);
      }
    }
    return historial;
  }

  @Override
  public InfoRegistrarIncentivoOut consultarSolicitudModernizacion(Long id)
      throws ElementoNoEncontradoException {
    SolicitudModernizacionEntity infoSolicitud = solicitudModernizacionRepository.consultarSolicitud(id);
    if (infoSolicitud != null) {
      log.info("Existe la solicitud");
      List<Propietario> consultarPropietariosPorPlaca = propietarioService.consultarPropietariosPorPlaca(
          infoSolicitud.getSolicitudProcesoCiudadano().getPlaca());
      List<PropietarioDTO> listPropietarios = new ArrayList<>();
      if (consultarPropietariosPorPlaca != null && !consultarPropietariosPorPlaca.isEmpty()) {
        consultarPropietariosPorPlaca.forEach(
            propietario -> {
              PropietarioDTO propietarioDTO = PropietarioDTO.builder()
                  .id(propietario.getId())
                  .nombres(propietario.getPersonaHQ().getNombreCompletoORsocial())
                  .tipoDoc(propietario.getPersonaHQ().getTipoDocumento())
                  .numDoc(propietario.getPersonaHQ().getNumeroDocumento())
                  .fechaPropiedad(propietario.getFechaInicioPropiedad())
                  .estado(propietario.getEstado())
                  .tipoDocod(propietario.getPersonaHQ().getTipoDocumentoAbrev())
                  .correo(propietario.getPersonaHQ().getEmail())
                  .build();
              log.info("Propietario {}", propietarioDTO);
              listPropietarios.add(propietarioDTO);
            });
      } else {
        log.info("No se encontraron propietarios");
      }
      return InfoRegistrarIncentivoOut.builderDTO()
          .placa(infoSolicitud.getSolicitudProcesoCiudadano().getPlaca())
          .solicitud(infoSolicitud.getSmodercargId())
          .tipoModernizacion(
              infoSolicitud.getSolicitudProcesoCiudadano().getTipoProceso().getNombre())
          .fechaRegistro(infoSolicitud.getSolicitudProcesoCiudadano().getFechaRegistro().toString())
          .estadoSolicitud(infoSolicitud.getSolicitudProcesoCiudadano().getEstado())
          .tipoDocumento(infoSolicitud.getSolicitudProcesoCiudadano().getPersonaCrei().getTipoDoc())
          .numeroDocumento(
              infoSolicitud.getSolicitudProcesoCiudadano().getPersonaCrei().getNumeroDoc())
          .valor(infoSolicitud.getValorReconocimiento())
          .listPropietarios(listPropietarios)
          .build();
    } else {
      throw new ElementoNoEncontradoException("No se encontró la solicitud");
    }
  }

  @Override
  public PropietarioDTO obtenerInfoPersonaById(Long id) throws ElementoNoEncontradoException {
    PersonaCiudadanoEntity infoCiudadanoEntity = personaCiudadanoService.obtenerPorId(id);
    if (infoCiudadanoEntity != null) {
      String nombreCompleto = UtilitiesPersona.construirNombreCompleto(
          infoCiudadanoEntity.getPrimerNombre(),
          infoCiudadanoEntity.getSegundoNombre(),
          infoCiudadanoEntity.getPrimerApellido(),
          infoCiudadanoEntity.getSegundoApellido());
      return PropietarioDTO.builder()
          .id(infoCiudadanoEntity.getId())
          .nombres(nombreCompleto)
          .tipoDoc(infoCiudadanoEntity.getTipoDoc())
          .numDoc(infoCiudadanoEntity.getNumeroDoc())
          .correo(infoCiudadanoEntity.getEmail())
          .build();
    } else {
      throw new ElementoNoEncontradoException(
          "No se encontró informacion asociada al Id de persona consultado");
    }
  }

  @Override
  public List<LogProcesoDTO> obtenerEstadosDetalleMT(Long idSolicitud)
      throws ElementoNoEncontradoException {
    try {
      List<LogProcesoEntity> logProcesoLista = logProcesoService.obtenerPorId(idSolicitud);
      if (!Objects.isNull(logProcesoLista) && !logProcesoLista.isEmpty()) {
        return logProcesoMapper.entidadToDto(logProcesoLista);
      }
    }catch (Exception e){
        log.info("No se LOG PROCESO");
    }
    return Collections.emptyList();
  }

  @Override
  public List<ComentarioMTDTO> obtenerComentariosMT(Long idSolicitud)
      throws ElementoNoEncontradoException {
    List<ComentarioMTDTO> listaComentarios = comentarioMTMapper
        .entidadToDto(iComentarioMTService.obtenerComentarioMT(idSolicitud));

    if (listaComentarios != null && !listaComentarios.isEmpty()) {
      return listaComentarios;
    }
    return new ArrayList<>();
  }

  @Override
  public CertificadoCumplimientoDTO obtenerCertificadoCumplimientoByIdSolicitud(String idPMVC)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    SmRaCercumreqEntity smRaCercumreqEntidad = smRaCercumreqRepository.obtenerCercumreq(idPMVC).get(0);
    if (smRaCercumreqEntidad == null) {
      return null;
    }
    CertificadoCumplimientoDTO certificadoCumplimiento = certificadoCumplimientoMapper.mapToDto(smRaCercumreqEntidad);
    certificadoCumplimiento.setCertificadoCumplimientoAutomotor(
        certificadoCumplimientoAutomotorMapper.mapToDto(
            smRaCercumreqEntidad.getSmRaCercumvehEntidadList()));
    certificadoCumplimiento.setCertificadoCumplimientoPropietario(
        certificadoCumplimientoPropietarioMapper.mapToDto(
            smRaCercumreqEntidad.getSmRaPolcauproEntidadList()));
    for (CertificadoCumplimientoPropietarioDTO propietario : certificadoCumplimiento
        .getCertificadoCumplimientoPropietario()) {
      InfoPersonaDTO infoPersona = iPersonaService.consultarinfoBasicaPorIdPersona(null, null,
          propietario.getIdpersona());
      propietario.setNombre(infoPersona.getNombreRazon());
      propietario.setTipoDocumentoAbrev(infoPersona.getTipoDocumentoAbrev());
      propietario.setNroDocumento(infoPersona.getNumeroDocumento());
      propietario.setEmail(infoPersona.getEmail());
    }
    if (smRaCercumreqEntidad.getIdPersonaLeasing() != null) {
      InfoPersonaDTO infoPersona = iPersonaService.consultarinfoBasicaPorIdPersona(
          null, null, smRaCercumreqEntidad.getIdPersonaLeasing());
      CertificadoCumplimientoPropietarioDTO propietarioLeasing = new CertificadoCumplimientoPropietarioDTO();
      propietarioLeasing.setNombre(infoPersona.getNombreRazon());
      propietarioLeasing.setTipoDocumentoAbrev(infoPersona.getTipoDocumentoAbrev());
      propietarioLeasing.setNroDocumento(infoPersona.getNumeroDocumento());
      propietarioLeasing.setEmail(infoPersona.getEmail());
      certificadoCumplimiento.setPropietarioLeasing(propietarioLeasing);
    }

    // Validacion FTH carroceria
    if (smRaCercumreqEntidad.getFichaTecnicaHomologacionCarroceria() == null) {
      certificadoCumplimiento.setEsCarroceria(Boolean.FALSE);
    } else {
      certificadoCumplimiento.setEsCarroceria(Boolean.TRUE);
    }

    // validacion FTH carroceria
    TipoFTHDTO tipoFTH = iFthService.getTipoFTH(smRaCercumreqEntidad.getFichaTecnicaHomologacionVehiculo());
    if (tipoFTH.getIdCarroceria().equals("1")) {
      certificadoCumplimiento.setEsChasis(Boolean.TRUE);
      certificadoCumplimiento.setEsCarrozado(Boolean.FALSE);
    }
    if (tipoFTH.getIdCarroceria().equals("3")) {
      certificadoCumplimiento.setEsChasis(Boolean.FALSE);
      certificadoCumplimiento.setEsCarrozado(Boolean.TRUE);
    }

    // obtener placa y numero internacional
    Automotor automotor = iAutomotorService.getByIdRegistro(certificadoCumplimiento.getVehAutomotor());
    certificadoCumplimiento.setPlaca(automotor.getPlaca());
    certificadoCumplimiento.setVinAutomotor(automotor.getIdVehicularUnicoInternacional());
    certificadoCumplimiento.setIdPersonaLeasing(smRaCercumreqEntidad.getIdPersonaLeasing());
    ConsultarInfoTecnicaOut consultarInfoTecnicaOut = iInfoTecnicaAutomService
        .consultarInfoTecnica(certificadoCumplimiento.getVehAutomotor());
    certificadoCumplimiento.setTipoCombustible(consultarInfoTecnicaOut.getTipoCombustibleDescrip());
    return certificadoCumplimiento;
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
  public MensajeCargaOUT desistirSolicitud(TramiteCiudadanoPmvcDTO tramiteCiudadanoDTO)
      throws ErrorGeneralException {
    MensajeCargaOUT respuesta = new MensajeCargaOUT(Boolean.FALSE, null);
    try {
      MensajeCargaOUT tieneCert = iCertificadoDesintFisicaService.tieneCertificDesintegFisica(
          tramiteCiudadanoDTO.getPlaca());
      if (!tieneCert.isExitoso()) {
        informacionUsuario.setIdTransaccion(tramiteCiudadanoDTO.getIdSolicitud().toString());

        devolverReconocimiento(tramiteCiudadanoDTO);
        cambiarEstadoPostulacionCancelada(tramiteCiudadanoDTO);

        // Se agrega log para cambio de estado
        log.info("Cambiar estado. {}", tramiteCiudadanoDTO.getIdSolicitud());
        iCambioEstadoSolicitudService.cambiarEstadoSolicitud(
            tramiteCiudadanoDTO.getIdSolicitud(),
            EstadosSolicitudPmvcEnum.DESISTIDA.getCodigo(),
            "Desistimiento por parte del ciudadano");
        // Se ajusta el MANTIS 0000974, envio de notificacion de correo cuando se
        // desiste la solicitud
        // Se agrega log para envio de notificacion
        log.info("Enviar correo notif. {}", tramiteCiudadanoDTO.getIdSolicitud());
        // Se ejecuta el servicio para el envio de notificacion de correo
        iNotificacionModernizacionService.enviarCorreoNotificacion(
            tramiteCiudadanoDTO.getIdSolicitud(), null);
        // Se agrega log de envio de notificacion
        log.info("Envió correo notif. {}", tramiteCiudadanoDTO.getIdSolicitud());

        // Control de cambio CUR01130, cambio de estado revisión DIJIN.
        List<RevisionDijinDTO> revisionesDijin = iDijinService
            .consultarRevisionesDijinXPlaca(tramiteCiudadanoDTO.getPlaca());
        validacionesDijin(tramiteCiudadanoDTO, revisionesDijin);
        return new MensajeCargaOUT(Boolean.TRUE, null);
      } else {
        respuesta.setMensaje(ConstantesPmvc.PMVC_MJS_SOLICITUD_NO_DESISTIDA);
      }
    } catch (Exception exception) {
      log.info("Error al desistir solicitud.", exception);
      respuesta.setMensaje(ConstantesPMVCLibrary.MSJ_VAL_WS_NO_DISPONIBLES);
    }
    return respuesta;
  }

  private void validacionesDijin(
      TramiteCiudadanoPmvcDTO tramiteCiudadanoDTO, List<RevisionDijinDTO> revisionesDijin)
      throws ErrorGeneralException {
    if (revisionesDijin != null && !revisionesDijin.isEmpty()) {
      for (RevisionDijinDTO revisionDijin : revisionesDijin) {
        if (EstadosSolicitudPmvcEnum.ACEPTADA
            .getNombre()
            .equals(revisionDijin.getRevidijinResrevdijNombre().getNombre())
            && EstadoDocumentosEnum.NO_UTILIZADO
                .getId()
                .equals(revisionDijin.getEstadoDocumNombre())) {
          String motivoDijin = getMotivoDesintegDijinHomologado(
              tramiteCiudadanoDTO.getTipoModernizacion().getCodigo());
          if (revisionDijin.getRevidijinMotrevdijNombre().getNombre().equals(motivoDijin)) {
            String estadoAnterior = revisionDijin.getEstadoDocumNombre();
            revisionDijin.setEstadoDocumNombre(EstadoDocumentosEnum.UTILIZADO.getId());
            iDijinService.actualizaEstadoRevisionDijin(
                revisionDijin.getId(), EstadoDocumentosEnum.UTILIZADO.getId());
            LogEstadoDocIn logEstadoDocIn = new LogEstadoDocIn();
            logEstadoDocIn.setTipoDocumento(EtapasProcesoEnum.CER_DIJIN.toString());
            logEstadoDocIn.setIdDocumento(revisionDijin.getId().toString());
            logEstadoDocIn.setEstadoAnterior(estadoAnterior);
            logEstadoDocIn.setEstadoNuevo(revisionDijin.getEstadoDocumNombre());
            logEstadoDocIn.setDescripcion(
                "Cambio de estado por desistimiento de la solicitud de PMVC.");
            iDocumentoPmvcService.registrarLogEstadoDoc(logEstadoDocIn);
          }
        }
      }
    }
  }


  @Override
  public List<BancoDTO> consultarBanco() {
    List<BancoEntity> bancos = bancoRepository.findAllEstadoActivo();
    List<BancoDTO> bancosDTO = new ArrayList<>();
    bancos.forEach(banco -> bancosDTO.add(bancoMapper.mapToDto(banco)));
    return bancosDTO;
  }

  @Override
  public List<TipoCuentaDTO> consultarTipoCuenta() {
    List<TipoCuentaEntity> tipoCuentas = tipoCuentaRepository.findAllEstadoActivo();
    List<TipoCuentaDTO> tipoCuentaDTO = new ArrayList<>();
    tipoCuentas.forEach(tipoCuenta -> tipoCuentaDTO.add(tipoCuentaMapper.mapToDto(tipoCuenta)));
    return tipoCuentaDTO;
  }

  @Override
  public ValidacionModernizacionOut registrarSolicitudModernizacion(ValidacionModernizacionOut validacionModernizacionOut) {
    ValidacionModernizacionOut mensajeOut = new ValidacionModernizacionOut();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());

    if (!validarCamposObligatoriosRegistro(validacionModernizacionOut, mensajeOut)) {
      return mensajeOut;
    }
    informacionUsuario.setIdTransaccion(null);
    InfoSolicitudModernizacionDTO info = validacionModernizacionOut.getInfoSolicitudModernizacion();
    info.setPlaca(info.getPlaca().toUpperCase());

    try {
      SolicitudModernizacionEntity solicitudModernizacion;
      if (validacionModernizacionOut.getInfoSolicitudModernizacion().getId() != null) {
        solicitudModernizacion = solicitudModernizacionRepository.getPorId(validacionModernizacionOut.getInfoSolicitudModernizacion().getId());
        if (!validacionModernizacionOut.getInfoSolicitudModernizacion().isEsModificacion()) {
          solicitudModernizacion.setEstadoModernizacion(estadoModernizacionRepository.getByEstadoCodigo(EstadosCodigosModernizacionEnum.REGISTRADA.getCodigo()));
          solicitudModernizacionRepository.save(solicitudModernizacion);
        }
        SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano = solicitudModernizacion.getSolicitudProcesoCiudadano();
        informacionUsuario.setIdTransaccion(solicitudProcesoCiudadano.getId() == null ? null : solicitudProcesoCiudadano.getId().toString());
      } else {
        solicitudModernizacion = getSolicitudModernizacionEntity(validacionModernizacionOut);
      }

      validacionModernizacionOut.getInfoSolicitudModernizacion().setId(solicitudModernizacion.getSolicitudProcesoCiudadano().getId());
      mensajeOut = validacionModernizacionOut;
      guardarArchivosAdjuntos(validacionModernizacionOut.getInfoSolicitudModernizacion().getListaAnexos(), solicitudModernizacion);
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeOut.setExitoso(Boolean.TRUE);
    } catch (Exception e) {
      mensajeOut.setMensaje(ConstantesPmvc.MJS_ERROR_CREAR_SOLICITUD);
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
      log.info("Error al registrar la solicitud MODERNIZACION " + info.getPlaca(), e);
    }
    log.info("RetornaregistrarSolicitudMordernizacionmensajeout. " + info.getPlaca() + " mensajeOutregistrarSolicitudMordernizacion:" + mensajeOut);
    return mensajeOut;
  }

  private SolicitudModernizacionEntity getSolicitudModernizacionEntity(ValidacionModernizacionOut validacionModernizacionOut) {
    SolicitudModernizacionEntity solicitudModernizacion;
    Date fechaSistema = new Date();
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano = new SolicitudProcesoCiudadanoEntity();
    Optional<TipoProcesoEntity> tipoProceso = tipoProcesoRepository.findByCodigo("MVC");
    solicitudProcesoCiudadano.setTipoProceso(tipoProceso.orElse(null));
    solicitudProcesoCiudadano.setRequierePago(tipoProceso.map(TipoProcesoEntity::getRequierePago).orElse(null));
    solicitudProcesoCiudadano.setPlaca(validacionModernizacionOut.getInfoSolicitudModernizacion().getPlaca());
    solicitudProcesoCiudadano.setFechaRegistro(fechaSistema);
    solicitudProcesoCiudadano.setAceptaTerminoCondiciones(1);
    solicitudProcesoCiudadano.setFechAceptaTerminosCondicion(fechaSistema);

    List<PersonaCiudadanoEntity> ciudadano = personaCiudadanoRepository.findByTipoDocAndNumeroDoc(informacionUsuario.getTipoDocUsuario(), informacionUsuario.getNumDocUsuario());
    solicitudProcesoCiudadano.setPersonaCrei(ciudadano.get(0));
    solicitudProcesoCiudadano.setEstado(EstadoSolicitudCiudadanoEnum.REGISTRADO.getCodigo());
    solicitudProcesoCiudadano.setSubTipoProceso(subTipoProcesoMapper.mapToEntity(validacionModernizacionOut.getInfoSolicitudModernizacion().getTipoModernizacion()));
    solicitudProcesoCiudadanoRepository.save(solicitudProcesoCiudadano);
    informacionUsuario.setIdTransaccion(solicitudProcesoCiudadano.getId() == null ? null : solicitudProcesoCiudadano.getId().toString());

    solicitudModernizacion = new SolicitudModernizacionEntity();
    solicitudModernizacion.setEstadoModernizacion(estadoModernizacionRepository.getByEstadoCodigo(EstadosCodigosModernizacionEnum.REGISTRADA.getCodigo()));
    solicitudModernizacion.setSmodercargFecha(fechaSistema);
    solicitudModernizacion.setSolicitudProcesoCiudadano(solicitudProcesoCiudadano);

    AutomotorEntity automotor = automotorMapper.mapToEntity(iAutomotorService.getByPlaca(validacionModernizacionOut.getInfoSolicitudModernizacion().getPlaca()));
    solicitudModernizacion.setAutomotor(automotor);

    if (validacionModernizacionOut.getInfoSolicitudModernizacion().isRequiereFecha() && validacionModernizacionOut.getInfoSolicitudModernizacion().getFechaHechos() != null) {
      solicitudModernizacion.setFechaHechos(FechaUtilidad.convertirStringToDate(validacionModernizacionOut.getInfoSolicitudModernizacion().getFechaHechos()));
    }
    if (solicitudProcesoCiudadano.getSubTipoProceso().getCodigo().equals(SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId())) {
      solicitudModernizacion.setTecnologiasLimpias((validacionModernizacionOut.getInfoSolicitudModernizacion().isTecnologiaLimpia()) ? "S" : "N");
    }
    solicitudModernizacionRepository.save(solicitudModernizacion);
    guardarInformacionVehiculo(solicitudModernizacion);
    return solicitudModernizacion;
  }

  private boolean validarCamposObligatoriosRegistro(ValidacionModernizacionOut validacionModernizacionOut, MensajeCargaOUT mensajeOut) {
    boolean valido = true;
    StringBuilder validaciones = new StringBuilder();
    validaciones.append("<ul>");
    if (validacionModernizacionOut.getInfoSolicitudModernizacion() != null) {
      valido = validarInformacionSolicitud(validacionModernizacionOut, validaciones, valido);
    } else {
      valido = false;
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_VALIDACIONES_INICIALES_OK).append(ConstantesPmvc.CERRAR_LIST_ITEM);
    }
    if (informacionUsuario.getNumDocUsuario() == null || informacionUsuario.getTipoDocUsuario() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_SOLICITANTE).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    validaciones.append(ConstantesPmvc.CERRAR_U_LIST_ITEM);

    if (!valido) {
      mensajeOut.setExitoso(true);
      mensajeOut.setMensaje(validaciones.toString());
    }
    return valido;
  }

  private boolean validarInformacionSolicitud(ValidacionModernizacionOut validacionModernizacionOut, StringBuilder validaciones, boolean valido) {
    if (validacionModernizacionOut.getInfoSolicitudModernizacion().getTipoModernizacion() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_TIPO).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (validacionModernizacionOut.getInfoSolicitudModernizacion().getPlaca() == null || validacionModernizacionOut.getInfoSolicitudModernizacion().getPlaca().length() == 0) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_PLACA).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (validacionModernizacionOut.getInfoSolicitudModernizacion().getListaAnexos() == null || validacionModernizacionOut.getInfoSolicitudModernizacion().getListaAnexos().isEmpty()) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_LISTA_ANEXOS).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    } else {
      valido = validarListaAnexos(validacionModernizacionOut, validaciones, valido);
    }

    if (validacionModernizacionOut.getInfoSolicitudModernizacion().getAutomotor() != null) {

      valido = validarInfoAutomotor(validacionModernizacionOut, validaciones, valido);

    } else {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO).append(ConstantesPmvc.CERRAR_LIST_ITEM);
    }
    return valido;
  }

  private boolean validarListaAnexos(ValidacionModernizacionOut validacionModernizacionOut, StringBuilder validaciones, boolean valido) {
    boolean anexar = false;
    for (ArchivoAdjuntoDTO archivo : validacionModernizacionOut.getInfoSolicitudModernizacion().getListaAnexos()) {
      //Raùl Triviño: Ajustes para incluir parametrización de anexos: Se cambia para que el sistema permita pasar a los archivos opcionales que no se han cargado en el sistema
      if (!archivo.isOpcional() && archivo.getId() != null && archivo.isEliminar() && (archivo.getDocumento() == null || archivo.getDocumento().length() == 0)) {
        anexar = true;
      } else {
        anexar = !archivo.isOpcional() && archivo.getId() == null && (archivo.getDocumento() == null || archivo.getDocumento().length() == 0);
      }
      //End Raúl Triviño
      if (anexar) {
        validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_ADD_ANEXOS).append(ConstantesPmvc.CERRAR_LIST_ITEM);
        valido = false;
        break;
      }
    }
    return valido;
  }

  private boolean validarInfoAutomotor(ValidacionModernizacionOut validacionModernizacionOut, StringBuilder validaciones, boolean valido) {
    InformacionAutomotorDTO informacionAutomotorDTO = validacionModernizacionOut.getInfoSolicitudModernizacion().getAutomotor();
    if (informacionAutomotorDTO.getMarca() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_MARCA).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getLinea() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_LINEA).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getClaseVehiculo() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_CLASE).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getEjes() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_EJES).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getColor() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_COLOR).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getPbv() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_PVB).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getTipoServicio() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_TIPOSERVICIO).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getModelo() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_MODELO).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getOrganismo() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_OT).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getConfiguracion() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_CONFIG).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }
    if (informacionAutomotorDTO.getTipoCarroceria() == null) {
      validaciones.append("<li>").append(ConstantesPmvc.MJS_VAL_CAMPOS_VEHICULO_TIPOCARRO).append(ConstantesPmvc.CERRAR_LIST_ITEM);
      valido = false;
    }

    valido = validarFechaHechos(validacionModernizacionOut, validaciones, valido);
    return valido;
  }

  private boolean validarFechaHechos(ValidacionModernizacionOut validacionModernizacionOut, StringBuilder validaciones, boolean valido) {
    //PENDIENTE FECHA DE LOS HECHOS
    // Ajuste CUR0571 Se valida que la fecha de los hechos para hurto sea de minimo un año a la fecha de la solicitud
    if (validacionModernizacionOut.getInfoSolicitudModernizacion().getTipoModernizacion().getCodigo().equals(SubtiposProcesoPmvcEnum.REPO_HURTO.getId())) {
      if (validacionModernizacionOut.getInfoSolicitudModernizacion().getFechaHechos() != null) {
        Date fechaSistema = new Date();
        Date fechaHurto = FechaUtilidad.convertirStringToDate(validacionModernizacionOut.getInfoSolicitudModernizacion().getFechaHechos());
        int diferencia = FechaUtilidad.diferenciaDeDosFechasEnDias(fechaSistema, fechaHurto);
        if (diferencia < 365) {
          validaciones.append("<li>").append(ConstantesPmvc.PMVC_MSJ_FECHA_HECHOS_HURTO).append(ConstantesPmvc.CERRAR_LIST_ITEM);
          valido = false;
        }
      } else {
        valido = false;
      }
    }
    return valido;
  }

  private void guardarInformacionVehiculo(SolicitudModernizacionEntity solicitudModernizacion) {
    Automotor automotor = iAutomotorService.getByPlaca(solicitudModernizacion.getSolicitudProcesoCiudadano().getPlaca());
    if (automotor != null) {
      try {
        DatosVehModernizacionEntity datosVehiculo = getDatosVehModernizacionEntity(solicitudModernizacion, automotor);
        datosVehModernizacionRepository.save(datosVehiculo);
      } catch (Exception e) {
        log.info("Error al guardar la información del vehiculo asociado a la solicitud");
      }
    }
  }

  private DatosVehModernizacionEntity getDatosVehModernizacionEntity(SolicitudModernizacionEntity solicitudModernizacion, Automotor automotor) throws ErrorGeneralException {
    DatosVehModernizacionEntity datosVehiculo = datosVehModernizacionRepository.consultarPorPlaca(automotor.getPlaca());
    if (datosVehiculo == null) {
      datosVehiculo = new DatosVehModernizacionEntity();
    }
    ConsultarFTHConItemsVehIn consultarFTHConItemsVehIn = new ConsultarFTHConItemsVehIn();
    consultarFTHConItemsVehIn.setIdAutomotor(automotor.getNroRegistro());
    List<Long> listaItems = new ArrayList<>();
    listaItems.add(Long.parseLong("82"));
    consultarFTHConItemsVehIn.setItemsFTH(listaItems);
    ConsultarFTHIContemsOut consultarFTHIContemsOut = iFthService.consultarFTHConItemsVeh(consultarFTHConItemsVehIn);
    if (consultarFTHIContemsOut != null && !consultarFTHIContemsOut.getItemsFTH().isEmpty() && consultarFTHIContemsOut.getItemsFTH() != null) {
      datosVehiculo.setCapacidadCarga(Integer.parseInt(consultarFTHIContemsOut.getItemsFTH().get(0).getValor()));
    }
    ConsultarInfoTecnicaOut consultarInfoTecnicaOut = iInfoTecnicaAutomService.getInfoTecnicaByPlaca(automotor.getPlaca());
    if (consultarInfoTecnicaOut != null) {
      datosVehiculo.setNroEjes(consultarInfoTecnicaOut.getEjes());
      datosVehiculo.setConfiguracion(consultarInfoTecnicaOut.getConfiguracionDescripcion());
    }
    datosVehiculo.setId(automotor.getNroRegistro());
    datosVehiculo.setAutoridadId(automotor.getIdAutoridad());
    datosVehiculo.setClaseId(automotor.getClaseVehiculo().getId());
    datosVehiculo.setColorId(Integer.parseInt(String.valueOf(automotor.getColor().getId())));
    datosVehiculo.setLindeaId(Integer.parseInt(String.valueOf(automotor.getLinea().getId())));
    datosVehiculo.setMarcaId(Integer.parseInt(String.valueOf(automotor.getMarca().getId())));
    datosVehiculo.setTipoCarroceriaid(Integer.parseInt(String.valueOf(automotor.getTipoCarroceria().getId())));
    datosVehiculo.setModelo(automotor.getModelo());
    datosVehiculo.setNroChasis(automotor.getAutomotorNrochasis() != null ? automotor.getAutomotorNrochasis() : null );
    datosVehiculo.setNroMotor(automotor.getNroMotor() != null ? automotor.getNroMotor() : null );
    datosVehiculo.setNroSerie(automotor.getNroSerie() != null ? automotor.getNroSerie() : null);
    datosVehiculo.setNroVin(automotor.getIdVehicularUnicoInternacional() != null ? automotor.getIdVehicularUnicoInternacional(): null );
    datosVehiculo.setPlaca(automotor.getPlaca());
    datosVehiculo.setTipoServicioId(automotor.getTipoServicio().getId().shortValue());
    datosVehiculo.setSolicitudPMVC(solicitudModernizacion);

    return datosVehiculo;
  }

  private void guardarArchivosAdjuntos(List<ArchivoAdjuntoDTO> listaArchivos, SolicitudModernizacionEntity solicitudModernizacion) {
    if (listaArchivos == null || solicitudModernizacion == null) {
      return;
    }
    log.info("Guardar archivos adjuntos {}", solicitudModernizacion.getSolicitudProcesoCiudadano().getId().toString());
    try {
      String urlBase = iComConstanteService.consultarConstante(ConstantesPmvc.GRUPO_SERVICIOS_CIUD, ConstantesPmvc.CONSTANTE_PMVC_FILE_SYSTEM).getValor();
      StringBuilder path = new StringBuilder();
      path.append(urlBase).append(ConstantesPmvc.validarPathSistemaOperativo()).append(solicitudModernizacion.getSolicitudProcesoCiudadano().getId().toString());
      path.append(ConstantesPmvc.validarPathSistemaOperativo());

      boolean crear = true;
      for (ArchivoAdjuntoDTO archivoAdjuntoDTO : listaArchivos) {
        crear = true;
        //Raùl Triviño: Ajustes para incluir parametrización de anexos: Se agrega validaciòn para que no entre a grabar archivos parametricos que no se han cargado
        if (archivoAdjuntoDTO.getId() != null) {
          if (archivoAdjuntoDTO.isEliminar()) {
            ArchivosModernizacionEntity archivo = archivosModernizacionRepository.getPorId(archivoAdjuntoDTO.getId().longValue());
            archivo.setEstado(EstadoArchivosSolicitudEnum.ANTERIORES.getCodigo());
            archivosModernizacionRepository.save(archivo);
          } else {
            crear = false;
          }
        } else if (archivoAdjuntoDTO.isOpcional() && archivoAdjuntoDTO.getDocumento() == null) {
          crear = false;
        }
        //En Raúl Triviño
        if (crear) {

          DocumentosIn documentosIn = new DocumentosIn();
          documentosIn.setArchivoBase64(archivoAdjuntoDTO.getDocumento());
          documentosIn.setNombreArchivo(archivoAdjuntoDTO.getNombre());
          documentosIn.setPath(path.toString());
          iDocumentoService.guardarDocumento(documentosIn);
          int index = archivoAdjuntoDTO.getNombre().indexOf(".");
          //se guarda el registro
          ArchivosModernizacionEntity archivosModernizacion = new ArchivosModernizacionEntity();
          archivosModernizacion.setEstado(EstadoArchivosSolicitudEnum.ACTUALES.getCodigo());
          archivosModernizacion.setExtension(archivoAdjuntoDTO.getNombre().substring(index, archivoAdjuntoDTO.getNombre().length()));
          archivosModernizacion.setNombreArchivo(archivoAdjuntoDTO.getNombre());
          String pathFinal = path.toString() + ConstantesPmvc.validarPathSistemaOperativo() + archivoAdjuntoDTO.getNombre();
          archivosModernizacion.setPath(pathFinal);
          archivosModernizacion.setSolicitudModernizacionEntity(solicitudModernizacion);

          AnexosEntity anexoAux = new AnexosEntity();
          anexoAux.setAnexosId(archivoAdjuntoDTO.getTipoAnexo().getId().intValue());
          anexoAux.setAnexosNombre(archivoAdjuntoDTO.getTipoAnexo().getNombre());

          archivosModernizacion.setTipoAnexo(anexoAux);

          archivosModernizacionRepository.save(archivosModernizacion);
        }
      }
    } catch (Exception e) {
      log.info("Error al guardar los archivos adjuntos, error  {0}", e);
    }
  }

  public void devolverReconocimiento(TramiteCiudadanoPmvcDTO tramiteCiudadanoPmvcDTO) {
    if (tramiteCiudadanoPmvcDTO
        .getTipoModernizacion()
        .getCodigo()
        .equals(SubtiposProcesoPmvcEnum.RECON_ECO_CON_TRM_SOAT.getId())
        || tramiteCiudadanoPmvcDTO
            .getTipoModernizacion()
            .getCodigo()
            .equals(SubtiposProcesoPmvcEnum.RECON_ECO_SIN_TRM_SOAT.getId())
        || tramiteCiudadanoPmvcDTO
            .getTipoModernizacion()
            .getCodigo()
            .equals(SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId())) {
      iDevolverReconocimientoAsignado.devolverReconocimientoAsignado(
          tramiteCiudadanoPmvcDTO.getIdSolicitud());
    }
  }

  private String getMotivoDesintegDijinHomologado(String codMotivoModernizacion) {
    TipoModernizacionDTO tipoModernizacion = iUtilitariosPmvcService.obtenerTipoModernPorCod(codMotivoModernizacion);
    List<MotivoRevisionDijinDTO> motivosDijin = iUtilitariosPmvcService.consultarMotivosRevisionXIdPostulacion(
        tipoModernizacion.getId().intValue());
    if (motivosDijin != null && !motivosDijin.isEmpty()) {
      return motivosDijin.get(0).getNombre();
    }
    return null;
  }

  public void cambiarEstadoPostulacionCancelada(TramiteCiudadanoPmvcDTO tramiteCiudadanoDTO) {
    iSolicitudModernizacionService.cambiarEstadoPostuladoPorIdPostulado(
        tramiteCiudadanoDTO.getIdSolicitud(), EstadosNombrePostulacionEnum.CANCELADA.getNombre());
  }
}
