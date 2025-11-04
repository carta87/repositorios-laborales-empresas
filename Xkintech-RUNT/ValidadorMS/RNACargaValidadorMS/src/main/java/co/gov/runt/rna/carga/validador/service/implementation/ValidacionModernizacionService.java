package co.gov.runt.rna.carga.validador.service.implementation;

import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.dto.api.Propietario;
import co.gov.runt.rna.carga.automotor.dto.api.RevisionTecnoMecanicaDTO;
import co.gov.runt.rna.carga.automotor.dto.api.Seguro;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHConItemsIn;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHOut;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.enums.ClaseVehiculosEnum;
import co.gov.runt.rna.carga.automotor.jpa.repository.CarroceriaRestringidaRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.MotinRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.PropietarioRepository;
import co.gov.runt.rna.carga.automotor.service.IAutomotorService;
import co.gov.runt.rna.carga.automotor.service.IConsultasAutomotorService;
import co.gov.runt.rna.carga.automotor.service.IConsultasPolizaService;
import co.gov.runt.rna.carga.automotor.service.IFthService;
import co.gov.runt.rna.carga.automotor.service.IInfoTecnicaAutomService;
import co.gov.runt.rna.carga.automotor.service.IPropietarioService;
import co.gov.runt.rna.carga.automotor.utilities.FechaUtil;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.utilidades.dto.CertificadoDesintegracionOut;
import co.gov.runt.rna.carga.utilidades.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.utilidades.dto.DetalleTramiteTransformacionOut;
import co.gov.runt.rna.carga.utilidades.dto.LogValidacionIn;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.utilidades.dto.TipoPMVC;
import co.gov.runt.rna.carga.utilidades.dto.TipoServicioPostulacionDTO;
import co.gov.runt.rna.carga.utilidades.dto.TramitesVehiculoIn;
import co.gov.runt.rna.carga.utilidades.dto.TramitesVehiculoOut;
import co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.enums.EstadoDocumentosEnum;
import co.gov.runt.rna.carga.utilidades.enums.EstadosPersonaEnum;
import co.gov.runt.rna.carga.utilidades.enums.TiposPersonaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.*;
import co.gov.runt.rna.carga.utilidades.service.*;
import co.gov.runt.rna.carga.utilidades.utilities.ConstantesUtilidad;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPMVCIn;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCIn;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCOut;
import co.gov.runt.rna.carga.validador.enums.*;
import co.gov.runt.rna.carga.validador.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.validador.service.IValidacionModernizacionService;
import co.gov.runt.rna.carga.validador.service.IValidacionNormalizacionService;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.Constante;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import co.gov.runt.utilidades.utilities.RangoFecha;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Clase que implementa las funcionalidades de la interfaz IValidacionModernizacionService
 *
 * @author Cindy Hernandez
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidacionModernizacionService implements IValidacionModernizacionService {

  private final IFthService iFthService;
  private final MotinRepository motinRepository;
  private final ITramiteService iTramiteService;
  private final IAutomotorService iAutomotorService;
  private final PersonaHQRepository personaHQRepository;
  private final TrasAutomRepository trasAutomRepository;
  private final IPropietarioService iPropietarioService;
  private final IComConstanteService iComConstanteService;
  private final LogProcesoRepository logProcesoRepository;
  private final ILogValidacionService logValidacionService;
  private final PropietarioRepository propietarioRepository;
  private final ISolicitudPmvcService iSolicitudPmvcService;
  private final IConsultasPolizaService consultasPolizaService;
  private final DenunciaHurtoRepository denunciaHurtoRepository;
  private final PostulacionHQRepository postulacionHQRepository;
  private final SolicitudPmvcRepository solicitudPmvcRepository;
  private final IInfoTecnicaAutomService iInfoTecnicaAutomService;
  private final IConsultasAutomotorService iConsultasAutomotorService;
  private final ISolicitudCiudadanoService iSolicitudCiudadanoService;
  private final ICertificadoDesintFisicaService certificadoDesintFisicaService;
  private final CarroceriaRestringidaRepository carroceriaRestringidaRepository;
  private final IValidacionNormalizacionService iValidacionNormalizacionService;
  private final SolicitudModernizacionRepository solicitudModernizacionRepository;
  private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;

  @Override
  public MensajeCargaOUT validarMedidasCautelares(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException {
    try {
      List<String> parametros = new ArrayList<>();
      parametros.add(nroPlaca);
      MensajeCargaOUT tieneMedidasCautelares =
          iConsultasAutomotorService.validarMedidasCautelares(nroPlaca);
      if (tieneMedidasCautelares.isExitoso()) {
        registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0573.getCodigo(), null, null, idSolicitud);
        return new MensajeCargaOUT(Boolean.TRUE, null);
      } else {
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0573.getCodigo(),
                MotivoRechazoPmvcEnum.LIMITACION_PROPIEDAD.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarGravamenes(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException {
    try {
      List<String> parametros = new ArrayList<>();
      if (idSolicitud == null || nroPlaca == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS );
      }
      MensajeCargaOUT respuestaGravamenes =
          iConsultasAutomotorService.consultarGravamenes(nroPlaca);
      // FB -> 1
      if (CodigoRespuestaEnum.FALLIDO.toString().equals(respuestaGravamenes.getCodigoResultado())) {
        // FB -> 2
        registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0575.getCodigo(), null, null, idSolicitud);
        return new MensajeCargaOUT(Boolean.TRUE, null);
      } else { // FA -> 5.1
        parametros.add(nroPlaca);
        parametros.add(respuestaGravamenes.getDescripcionRespuesta());
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0575.getCodigo(),
                MotivoRechazoPmvcEnum.GRAVAMENES.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  private MensajeCargaOUT registrarLogValidacion(
      boolean exito,
      final String casoUso,
      final Integer idcausal,
      final List<String> parametros,
      final Long solicitud)
      throws ErrorGeneralException {
    LogValidacionIn logValidacionIn = new LogValidacionIn();
    if (idcausal != null) {
      logValidacionIn.setCodigoMotivoRechazo(idcausal.toString());
    }
    logValidacionIn.setResultadoValidacion(
        exito
            ? ResultadoLogValidaEnum.EXITOSO.getValor()
            : ResultadoLogValidaEnum.FALLIDA.getValor());
    logValidacionIn.setIdSolicitud(solicitud);
    logValidacionIn.setCodigoValidacion(casoUso);
    logValidacionIn.setParametros(parametros);
    return logValidacionService.registrarLogValidador(logValidacionIn);
  }

  @Override
  public MensajeCargaOUT validarMaximoSolicitudes(Long idSolicitud) throws ErrorGeneralException {
    try {
      if (idSolicitud == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }
      SolicitudProcesoCiudadanoEntity solicitudCiudadano =
          iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
      if (solicitudCiudadano == null) {
        return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.ERROR_NO_SOLICITUD, idSolicitud.intValue()));
      }

      Automotor automotor = iAutomotorService.getByPlaca(solicitudCiudadano.getPlaca());
      Date fechaValidarReconocimiento =
          FechaUtilidad.convertirStringToDate(
              iComConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                  ConstantesKeysPmvcEnum.FECHA_VALIDAR_RECONOCIMIENTO_ECONOMICO.toString()));

      List<String> estados = new ArrayList<>();
      estados.add(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre());
      estados.add(EstadosSolicitudPmvcEnum.APROBADA.getNombre());
      estados.add(EstadosSolicitudPmvcEnum.DISPONIBILIDAD_EXISTENTE.getNombre());
      estados.add(EstadosSolicitudPmvcEnum.DISPONIBILIDAD_PENDIENTE.getNombre());
      estados.add(EstadosSolicitudPmvcEnum.INCENTIVO_PAGADO.getNombre());
      estados.add(EstadosSolicitudPmvcEnum.INCENTIVO_RECONOCIDO.getNombre());
      estados.add(EstadosSolicitudPmvcEnum.DEVUELTA.getNombre());
      estados.add(EstadosSolicitudPmvcEnum.REGISTRO_INICIAL.getNombre());

      int numMaxPMVC =
          Integer.parseInt(
              iComConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                  ConstantesKeysPmvcEnum.NUMERO_MAXIMO_PMVC.toString()));

      List<String> propNovalidos = new ArrayList<>();

      List<Propietario> listarPropietarios =
          iPropietarioService.consularPropietariosVehiculo(automotor.getNroRegistro());
      listarPropietarios.forEach(
          propietario ->
              validarMaximSolicitudesProp(
                  propietario,
                  estados,
                  fechaValidarReconocimiento,
                  numMaxPMVC,
                  propNovalidos,
                  idSolicitud));
      if (propNovalidos.isEmpty()) {
        MensajeCargaOUT respuesta =
            registrarLogValidacion(
                Boolean.TRUE, CasoUsoRNAEnum.CUR0584.getCodigo(), null, null, idSolicitud);
        if (respuesta.isExitoso()) {
          return new MensajeCargaOUT(Boolean.TRUE, null);
        } else {
          return respuesta;
        }
      } else {
        List<String> parametros = new ArrayList<>();
        parametros.add(String.join(",", propNovalidos));
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(
                false,
                CasoUsoRNAEnum.CUR0584.getCodigo(),
                MotivoRechazoPmvcEnum.PMVC_NUMERO_MAXIMO_POSTULACIONES.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarCaracteristicasBasicas(Long idSolicitud, String placa)
      throws ErrorGeneralException {
    try {
      Automotor automotor = iAutomotorService.getByPlaca(placa);
      if (automotor.getClaseVehiculo() != null
          && automotor.getMarca() != null
          && automotor.getLinea() != null) {
        boolean esSinClase =
            ConstantesValidador.SIN_CLASE_LIST.stream()
                .anyMatch(e -> e.equals(automotor.getClaseVehiculo().getNombre()));
        boolean esSinMarca =
            ConstantesValidador.SIN_MARCA_LIST.stream()
                .anyMatch(e -> e.equals(automotor.getMarca().getNombre()));
        boolean esSinLinea =
            ConstantesValidador.SIN_LINEA_LIST.stream()
                .anyMatch(e -> e.equals(automotor.getLinea().getNombre()));
        if (!esSinClase && !esSinMarca && !esSinLinea) {
          registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0701.getCodigo(), null, null, idSolicitud);
          return new MensajeCargaOUT(Boolean.TRUE, null);
        }
      }
      registrarLogValidacion(Boolean.FALSE,
          CasoUsoRNAEnum.CUR0701.getCodigo(),
          MotivoRechazoPmvcEnum.CARACTERISTICAS_BASICAS.getCodigo(),
          Collections.singletonList(placa),
          idSolicitud);
      return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_VALIDACION_CARACTERISTICAS_FALLIDA);
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarVehiculoPendienteNormalizar(Long idSolicitud, String placa)
      throws ErrorGeneralException {
    try {
      int valorMalMatricula = 0;
      int valorSolicitudesNormalizacion = 0;

      // marcado como mal matriculado
      MensajeCargaOUT malMatricula = iAutomotorService.validarMalMatriculado(placa);

      if (malMatricula.isExitoso()) {
        // esta como mal matriculado
        valorMalMatricula = 1;
      }

      // no tenga una solicitud de normalizacion en estado REGISTRADA o ACEPTADA
      List<String> estados = new ArrayList<>();
      estados.add(EstadosNormalizacionEnum.REGISTRADA.getDescripcion());
      estados.add(EstadosNormalizacionEnum.ACEPTADA.getDescripcion());
      SolicitudesPNVCIn solicitudesPNVCIn = new SolicitudesPNVCIn();
      solicitudesPNVCIn.setIdSolicitud(idSolicitud);
      solicitudesPNVCIn.setPlaca(placa);
      solicitudesPNVCIn.setEstados(estados);

      List<SolicitudesPNVCOut> solicitudesPNVCOut =
          iValidacionNormalizacionService.getSolEstByPlaca(solicitudesPNVCIn);
      valorSolicitudesNormalizacion = solicitudesPNVCOut.size();

      if (valorMalMatricula == 0 && valorSolicitudesNormalizacion == 0) {

        registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0700.getCodigo(), null, null, idSolicitud);
        return new MensajeCargaOUT(Boolean.TRUE, null);
      } else {
        List<String> parametros = new ArrayList<>();
        parametros.add(placa);
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0700.getCodigo(),
                MotivoRechazoPmvcEnum.VAL_VEH_PENDIENTE_NORMALIZAR_ERROR.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarTieneCertificacionAccidente(Long idSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {

    boolean valido = false;
    Integer codigoCausal = null;
    List<String> paremetros = new ArrayList<>();

    if (idSolicitud == null) {
      return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
    }

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);

    if (solicitudCiudadano == null) {
      codigoCausal = MotivoRechazoPmvcEnum.SOLICITUD_NO_EXISTE.getCodigo();
      paremetros.add(idSolicitud.toString());
      MensajeCargaOUT respuestaCausal =
          registrarLogValidacion(
              valido, CasoUsoRNAEnum.CUR0586.getCodigo(), codigoCausal, paremetros, idSolicitud);
      return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
    }

    SolicitudModernizacionEntity solModernizaCargEntidad =
        solicitudModernizacionRepository.consultarSolicitud(idSolicitud);

    if (solModernizaCargEntidad == null) {
      codigoCausal = MotivoRechazoPmvcEnum.SOLICITUD_NO_EXISTE.getCodigo(); // SOLICITUD_NO_EXISTE
      paremetros.add(idSolicitud.toString());
      MensajeCargaOUT respuestaCausal =
          registrarLogValidacion(
              valido, CasoUsoRNAEnum.CUR0586.getCodigo(), codigoCausal, paremetros, idSolicitud);
      return  new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
    }

    ComConstanteEntity constanteValidarIPAT =
        iComConstanteService.consultarConstante(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.VALIDAR_IPAT.toString());

    Date fechaHechos = solModernizaCargEntidad.getFechaHechos();
    String fechaHechosStr = FechaUtilidad.convertirDateToString(fechaHechos);

    if (constanteValidarIPAT.getValor().equals("SI")) {
      MensajeCargaOUT validarCertiAccidente =
          iConsultasAutomotorService.validarVehiculoTieneCertificacionAccidente(
              solicitudCiudadano.getPlaca(), fechaHechosStr);

      if (validarCertiAccidente
          .getCodigoResultado()
          .equals(CodigoRespuestaEnum.EXITOSO.toString())) {
        // tiene certificado
        registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0586.getCodigo(), codigoCausal, null, idSolicitud);
        return new MensajeCargaOUT(Boolean.TRUE, null);
      } else {
        // no tiene certificado
        codigoCausal = MotivoRechazoPmvcEnum.CERTIFICADO_IPAT.getCodigo();
        paremetros.add(solicitudCiudadano.getPlaca());
        paremetros.add(fechaHechosStr);
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(
                valido, CasoUsoRNAEnum.CUR0586.getCodigo(), codigoCausal, paremetros, idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta() );
      }
    } else {
      // validacion desactivada
      codigoCausal = MotivoRechazoPmvcEnum.VALIDACION_DESACTIVADA.getCodigo();
      MensajeCargaOUT respuestaCausal =
          registrarLogValidacion(Boolean.TRUE,
                  CasoUsoRNAEnum.CUR0586.getCodigo(), codigoCausal, null, idSolicitud);
      return new MensajeCargaOUT(Boolean.TRUE, respuestaCausal.getDescripcionRespuesta());
    }
  }

  private void validarMaximSolicitudesProp(
      Propietario propietario,
      List<String> estados,
      Date fechaValidarReconocimiento,
      int numMaxPMVC,
      List<String> propNovalidos,
      Long idSolicitudCiud) {
    SolicitudesPMVCIn solicitudesPMVCIn = new SolicitudesPMVCIn();
    solicitudesPMVCIn.setTipoDocumento(propietario.getPersonaHQ().getTipoDocumento());
    solicitudesPMVCIn.setNumeroDocumento(propietario.getPersonaHQ().getNumeroDocumento());
    solicitudesPMVCIn.setEstados(estados);
    addSubtipoPmvc(solicitudesPMVCIn);

    List<SolicitudModernizacionEntity> solicitudesPMVC =
        solicitudModernizacionRepository.getSolicitudesPMVC(
            solicitudesPMVCIn.getTipoDocumento(),
            solicitudesPMVCIn.getNumeroDocumento(),
            solicitudesPMVCIn.getCodTipoSubproceso(),
            solicitudesPMVCIn.getEstados());
    int numeroSolicitudes = 0;
    for (SolicitudModernizacionEntity solicitud : solicitudesPMVC) {
      if (Objects.equals(idSolicitudCiud, solicitud.getSolicitudProcesoCiudadano().getId())) {
        continue;
      }
      if (EstadosSolicitudPmvcEnum.INCENTIVO_PAGADO
              .getNombre()
              .equals(solicitud.getEstadoModernizacion().getEstadoNombre())
          || EstadosSolicitudPmvcEnum.INCENTIVO_RECONOCIDO
              .getNombre()
              .equals(solicitud.getEstadoModernizacion().getEstadoNombre())
          || EstadosSolicitudPmvcEnum.REGISTRO_INICIAL
              .getNombre()
              .equals(solicitud.getEstadoModernizacion().getEstadoNombre())) {
        Date fechaInicioEstado =
            logProcesoRepository.fechaInicioEstado(
                solicitud.getSolicitudProcesoCiudadano().getId(),
                solicitud.getEstadoModernizacion().getEstadoNombre());
        if (fechaInicioEstado.after(fechaValidarReconocimiento)) {
          numeroSolicitudes++;
        }
      } else {
        numeroSolicitudes++;
      }
    }
    if (numeroSolicitudes >= numMaxPMVC) {
      propNovalidos.add(
          solicitudesPMVCIn.getTipoDocumento() + " " + solicitudesPMVCIn.getNumeroDocumento());
    }
  }

  private void addSubtipoPmvc(SolicitudesPMVCIn solicitudesPMVCIn) {

    List<String> subtiposProceso = new ArrayList<>();
    subtiposProceso.add(SubtiposProcesoPmvcEnum.RECON_ECO_CON_TRM_SOAT.getId());
    subtiposProceso.add(SubtiposProcesoPmvcEnum.RECON_ECO_SIN_TRM_SOAT.getId());
    subtiposProceso.add(SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId());
    solicitudesPMVCIn.setCodTipoSubproceso(subtiposProceso);
  }

  @Override
  public MensajeCargaOUT validarPesoBrutoVehicular(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException {
    boolean valido = false;

    try {
      // Consulta de la constante
      // rtrivino: Ajuste de la lectura de la constante
      String constante =
          iComConstanteService.consultarConstanteValor(
              ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
              ConstantesKeysPmvcEnum.MINIMO_PESO_BRUTO_VEHICULAR.toString());

      // FB->1 Consulta vehiculo, clase
      Automotor automotor = iAutomotorService.getByPlaca(nroPlaca);
      if (automotor != null && automotor.getClaseVehiculo() != null) {
        // FB->2 Clase de vehículo es 'CAMION'
        if (ClaseVehiculosEnum.CAMION.getCodigo().shortValue()
            == automotor.getClaseVehiculo().getId()) {
          valido = validarInformacionFTH(automotor.getNroRegistro(), constante);
        } else if (ClaseVehiculosEnum.TRACTOCAMION.getCodigo().shortValue()
            == automotor.getClaseVehiculo().getId()) {
          // FA->5.1 Clase de vehículo es TRACTOCAMIÓN
          valido = true;
        }
      }

      if (valido) {
        // Log exito
        // FB->6 registro de log
        registrarLogValidacion(valido, CasoUsoRNAEnum.CUR0579.getCodigo(), null, null, idSolicitud);
        // FB->7
        return new MensajeCargaOUT(Boolean.TRUE, null);
      } else {
        // FA->5.3 Vehículo NO tiene PBV en el RNA o es menor al parámetro
        // FA->5.4 Vehículo NO tiene PBV en la FTH o es menor al parámetro
        // Log error
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(
                valido,
                CasoUsoRNAEnum.CUR0579.getCodigo(),
                MotivoRechazoPmvcEnum.VALIDACION_PBV_PMVC.getCodigo(),
                Collections.singletonList(nroPlaca),
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      // FB->8 fin
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarCertificacionMotin(Long idSolicitud) throws ErrorGeneralException {
    try {
      if (idSolicitud == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }
      SolicitudModernizacionEntity solModernizaCargEntidad =
          solicitudModernizacionRepository.consultarSolicitud(idSolicitud);

      if (solModernizaCargEntidad == null) {
        return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.MSJ_VAL_SOLICITUD, idSolicitud.intValue()));
      }

      Date fechaHechos = solModernizaCargEntidad.getFechaHechos();
      String placa = solModernizaCargEntidad.getSolicitudProcesoCiudadano().getPlaca();
      MotinEntity motinEntidad = motinRepository.getCertificadoMotinNoUtil(placa);

      if (motinEntidad == null) {
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0581.getCodigo(),
                MotivoRechazoPmvcEnum.CERTIFICACION_MOTIN.getCodigo(),
                Collections.singletonList(placa),
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      if (motinEntidad.getFechaExpedicion().before(fechaHechos)) {
        List<String> parametros = new ArrayList<>();
        parametros.add(placa);
        parametros.add(FechaUtilidad.convertirDateToStringDos(fechaHechos));
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(
                Boolean.FALSE,
                CasoUsoRNAEnum.CUR0581.getCodigo(),
                MotivoRechazoPmvcEnum.CERT_MOTIN_FECH_EXP.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());

      } else {
        ComConstanteEntity constante =
            iComConstanteService.consultarConstante(
                ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                ConstantesKeysPmvcEnum.FECHA_DECRETO.toString());
        Date fechaDecreto = FechaUtilidad.convertirStringToDateShort(constante.getValor());
        if (fechaHechos.before(fechaDecreto)) {
          MensajeCargaOUT respuestaCausal =
              registrarLogValidacion(
                  Boolean.FALSE,
                  CasoUsoRNAEnum.CUR0581.getCodigo(),
                  MotivoRechazoPmvcEnum.CERT_MOTIN_FECH_DEC.getCodigo(),
                  Arrays.asList(placa, constante.getValor()),
                  idSolicitud);
          return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
        }
      }
      registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0581.getCodigo(), null, null, idSolicitud);
      return new MensajeCargaOUT(Boolean.TRUE, null);

    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarDenunciaHurto(Long idSolicitud, String fecha)
      throws ErrorGeneralException {
    try {
      if (idSolicitud == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }
      SolicitudModernizacionEntity solModernizaCarg =
          solicitudModernizacionRepository.consultarSolicitud(idSolicitud);
      if(solModernizaCarg == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_NO_ENCUENTRA_PMVC_SOLICITUD + idSolicitud.intValue());
      }
      String placa = solModernizaCarg.getSolicitudProcesoCiudadano().getPlaca();
      DenunciaHurtoEntity denunciaHurto =
          denunciaHurtoRepository.obtenerDenuncia(solModernizaCarg.getAutomotor().getNroRegistro());
      if (denunciaHurto == null) {
        List<String> parametros = new ArrayList<>();
        parametros.add(placa);
        MensajeCargaOUT respuestaCausal= registrarLogValidacion(Boolean.FALSE,
            CasoUsoRNAEnum.CUR01147.getCodigo(),
            MotivoRechazoPmvcEnum.PMVC_ESTADO_UTILIZADO.getCodigo(),
            parametros,
            idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
      Date dateobj = sdf.parse(fecha);
      ComConstanteEntity constanteFechaDecreto =
          iComConstanteService.consultarConstante(
              ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
              ConstantesKeysPmvcEnum.FECHA_DECRETO.toString());
      Date fechaDecreto =
          FechaUtilidad.convertirStringToDateSlash(constanteFechaDecreto.getValor());
      Date hurto = denunciaHurto.getFechaHurto();
      LocalDate dateobjLocalDate = dateobj.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      LocalDate hurtoLocalDate = hurto.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      if (!hurtoLocalDate.equals(dateobjLocalDate)) {
        List<String> parametros = new ArrayList<>();
        parametros.add(placa);
        parametros.add(fecha);
        MensajeCargaOUT respuestaCausal = registrarLogValidacion(Boolean.FALSE,
            CasoUsoRNAEnum.CUR01147.getCodigo(),
            MotivoRechazoPmvcEnum.PMVC_FECHA_DIF_DENUNCIA.getCodigo(),
            parametros,
            idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      if (denunciaHurto.getFechaHurto().before(fechaDecreto)) {
        List<String> parametros = new ArrayList<>();
        parametros.add(constanteFechaDecreto.getValor());
        MensajeCargaOUT respuestaCausal = registrarLogValidacion(Boolean.FALSE,
            CasoUsoRNAEnum.CUR01147.getCodigo(),
            MotivoRechazoPmvcEnum.PMVC_FECHA_DECRETO.getCodigo(),
            parametros,
            idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR01147.getCodigo(), null, null, idSolicitud);
      return new MensajeCargaOUT(Boolean.TRUE, null);
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public SolicitudPMVCOut validarPostulacionActiva(String nroPlaca, List<String> estados) {
    String fechaRegis = null;
    Automotor automotor = iAutomotorService.getByPlaca(nroPlaca);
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

  @Override
  public MensajeCargaOUT validarClasesdeVehCarroceria(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException {
    try {
      List<String> parametros = new ArrayList<>();
      parametros.add(nroPlaca);

      TipoPMVC tipoPMVC = iSolicitudPmvcService.obtenerPMVC(idSolicitud);
      parametros.add(tipoPMVC.getNombreSubProceso());

      if (idSolicitud == null || nroPlaca == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }
      // FB -> 1
      Automotor automotor = iAutomotorService.getByPlaca(nroPlaca);
      // FB -> 2
      MensajeCargaOUT validacionClaseCarga =
          iAutomotorService.validarClaseCarga(automotor.getClaseVehiculo().getId());
      if (!validacionClaseCarga.isExitoso()) { // FA -> 5.1
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0577.getCodigo(),
                MotivoRechazoPmvcEnum.CLASE_VEHICULO_DIFERENTE_CARGA.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      // FB -> 3
      MensajeCargaOUT validacionCarroceria =
          iAutomotorService.consultarCarroceriaRestringida(
              automotor.getTipoCarroceria().getId(),
              TipoCertificadoReposicionEnum.GENERAL_REP.getCodigo(),
              new Date());
      if (validacionCarroceria.isExitoso()) { // FA -> 5.2
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0577.getCodigo(),
                MotivoRechazoPmvcEnum.TIPO_CARROCERIA_NO_AUTORIZADA_PMVC.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      // FB -> 4
      // rtrivino: Ajuste de la constante a obtener: VALIDAR_BLINDAJE_POSTERIOR_POSTULACION
      String constante =
          iComConstanteService.consultarConstanteValor(
              ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
              ConstantesKeysPmvcEnum.VALIDAR_BLINDAJE_POSTERIOR_POSTULACION.toString());

      if ("SI".equals(constante)) {
        // FB -> 5
        MensajeCargaOUT validacionBlindaje = iAutomotorService.tieneRegistrosBlindaje(nroPlaca);
        if (validacionBlindaje.isExitoso()) { // FB -> 5.4
          MensajeCargaOUT respuestaCausal =
              registrarLogValidacion(Boolean.FALSE,
                  CasoUsoRNAEnum.CUR0577.getCodigo(),
                  MotivoRechazoPmvcEnum.VEHICULO_BLINDADO_PMVC.getCodigo(),
                  parametros,
                  idSolicitud);
          return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
        }
      }
      // FB -> 6 & FA -> 5.3
      registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0577.getCodigo(), null, null, idSolicitud);
      return new MensajeCargaOUT(Boolean.TRUE, null);
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarMaximoVehiculos(Long idSolicitud) throws ErrorGeneralException {
    try {
      if (idSolicitud == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }

      SolicitudProcesoCiudadanoEntity solicitud =
          iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
      int maxVehic =
          Integer.parseInt(
              iComConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                  ConstantesKeysPmvcEnum.NUMERO_MAXIMO_VEHICULOS.toString()));
      List<String> propNovalidos = new ArrayList<>();
      List<Set<PersonaHQEntity>> idPersonaPropietarios = obtenerPropietarios(solicitud.getPlaca());

      for (Set<PersonaHQEntity> listaPersonasProp : idPersonaPropietarios) {
        StringBuilder identsProd = new StringBuilder();
        int totalVehi = 0;
        for (PersonaHQEntity persona : listaPersonasProp) {
          totalVehi = (int) obtenerNumVehCargaPorProp(persona.getPersonaIdpersona()).getContenido();
          identsProd
              .append(persona.getTipoIdentEntidad().getId())
              .append(" ")
              .append(persona.getPersonaNrodocume());
        }
        if (totalVehi > maxVehic) {
          propNovalidos.add(identsProd.toString());
        }
      }
      if (!propNovalidos.isEmpty()) {
        List<String> paremetros = new ArrayList<>();
        paremetros.add(String.join(",", propNovalidos));
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR01136.getCodigo(),
                MotivoRechazoPmvcEnum.NUMERO_MAXIMO_VEHICULOS.getCodigo(),
                paremetros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR01136.getCodigo(), null, null, idSolicitud);
      return new MensajeCargaOUT(Boolean.TRUE, null);
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarTipoServicioVehiculo(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException {
    try {
      // 1 Obtener el tipo PMVC
      TipoPMVC tipoPMVC = iSolicitudPmvcService.obtenerPMVC(idSolicitud);
      if (tipoPMVC == null) {
        return new MensajeCargaOUT(Boolean.FALSE,ConstantesValidador.MSJ_NO_ENCUENTRA_PMVC_SOLICITUD + idSolicitud);
      }

      // 2. Obtener el tipo de servicio
      Automotor automotor = iAutomotorService.getByPlaca(nroPlaca);
      if (automotor == null) {
        log.error(
            MessageFormat.format(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA, idSolicitud),
            nroPlaca);
        return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA,nroPlaca));
      }

      // validar que el tipo de servicio sea particular o publico
      String tipoServicio = automotor.getTipoServicio().getNombre();
      if (!(TipoServicioEnum.PARTICULAR_VALIDADOR.getValor().equals(tipoServicio)
          || TipoServicioEnum.PUBLICO_VALIDADOR.getValor().equals(tipoServicio))) {
        log.error(ConstantesValidador.MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR);
        registrarLogValidacion(
            Boolean.FALSE,
            CasoUsoRNAEnum.CUR0574.getCodigo(),
            MotivoRechazoPmvcEnum.SERVICIO_NO_PERMITIDO.getCodigo(),
            Arrays.asList(nroPlaca, tipoPMVC.getNombreSubProceso()),
            idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR);
      }

      // 3. Con el tipo de PMVC y tipo de servicio recuperados en los pasos anteriores, el sistema
      // consulta la tabla de parametrización Tipo de PMVC Vs Tipo de servicio
      List<TipoServicioPostulacionDTO> tipoDeServicioList =
          iSolicitudPmvcService.getTipoServicioPostulacion(tipoPMVC.getIdSubProceso());

      // 4. El sistema valida que el tipo de servicio que se encuentra registrado para el vehículo
      // corresponda con el parametrizado para ese tipo de PMVC, es decir,
      // que el tipo de servicio del vehículo este permitido para realizar ese proceso solicitado.
      if (tipoDeServicioList.stream().noneMatch(e -> e.getNombre().equals(tipoServicio))) {
        // 5.1 Registrar log validacion Fallido
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0574.getCodigo(),
                MotivoRechazoPmvcEnum.SERVICIO_NO_PERMITIDO.getCodigo(),
                Arrays.asList(nroPlaca, tipoPMVC.getNombreSubProceso()),
                idSolicitud);
        // 5.2 Retornar estado Fallido
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      // 5. Registrar log validacion Exitoso
      registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0574.getCodigo(), null, null, idSolicitud);
      // 6. Retornar estado Exitoso
      return new MensajeCargaOUT(Boolean.TRUE, null);
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarMaximoVehiculosCrei(Long idSolicitud) throws ErrorGeneralException {
    try {
      if (idSolicitud == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }
      List<String> paremetros = new ArrayList<>();

      SolicitudProcesoCiudadanoEntity solicitudCiudadano =
          iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);

      if (solicitudCiudadano == null) {
        // No se registra en CSWPROC.SC_LOGVALIDA por no tener llave foranea de
        // LOGVALIDA_SOLPROCIUD_ID = idSolicitud.
        return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.MSJ_VAL_SOLICITUD, idSolicitud.intValue()));
      }

      // calcular la constante
      int maxVehiCrei =
          Integer.parseInt(
              iComConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                  ConstantesKeysPmvcEnum.NUMERO_MAXIMO_VEHICULOS_CREI.toString()));

      List<Set<PersonaHQEntity>> idPersonaPropietarios =
          obtenerPropietarios(solicitudCiudadano.getPlaca());
      List<String> propNovalidos = new ArrayList<>();
      for (Set<PersonaHQEntity> listaPersonasProp : idPersonaPropietarios) {
        StringBuilder identsProd = new StringBuilder();
        int totalVehi = 0;
        for (PersonaHQEntity persona : listaPersonasProp) {
          totalVehi = (int) obtenerNumVehCargaPorProp(persona.getPersonaIdpersona()).getContenido();
          identsProd
              .append(persona.getTipoIdentEntidad().getId())
              .append(" ")
              .append(persona.getPersonaNrodocume());
        }
        if (totalVehi > maxVehiCrei) {
          propNovalidos.add(identsProd.toString());
        }
      }
      if (!propNovalidos.isEmpty()) {
        paremetros.add(String.join(",", propNovalidos));
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR01271.getCodigo(),
                MotivoRechazoPmvcEnum.NUMERO_MAXIMO_VEHICULOS.getCodigo(),
                paremetros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
      registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR01271.getCodigo(), null, null, idSolicitud);
      return new MensajeCargaOUT(Boolean.TRUE, null);
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarMaximoSolicitudesCrei(Long idSolicitud)
      throws ErrorGeneralException {
    try {
      if (idSolicitud == null) {
        return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }

      SolicitudProcesoCiudadanoEntity solicitudCiudadano =
          iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
      if (solicitudCiudadano == null) {
        return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.MSJ_VAL_SOLICITUD, idSolicitud.intValue()));
      }

      int numMaxSolCrei =
          Integer.parseInt(
              iComConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                  ConstantesKeysPmvcEnum.NUMERO_MAXIMO_BENEFICIOS_CREI.toString()));

      List<Set<PersonaHQEntity>> idPersonaPropietarios =
          obtenerPropietarios(solicitudCiudadano.getPlaca());
      Set<String> propNovalidos = new HashSet<>();
      for (Set<PersonaHQEntity> listaPersonasProp : idPersonaPropietarios) {
        Set<String> identsProd = new HashSet<>();
        int totalSolic = 0;
        for (PersonaHQEntity persona : listaPersonasProp) {

          int solicitudesPMVC =
              solicitudPmvcRepository.getCantBenefCreiPorProp(
                  persona.getPersonaIdpersona(), idSolicitud);
          String solicitudesCargExcept =
              solicitudProcesoCiudadanoRepository.cantidadSolicitudesCargExcept(
                  persona.getPersonaNrodocume());
          totalSolic = totalSolic + (solicitudesPMVC + Integer.parseInt(solicitudesCargExcept));
          log.info("LOGINFO");
          log.info(
              "validarMaximoSolicitudesCrei id prppetario {} totalSolic:{}",
              persona.getPersonaIdpersona(),
              totalSolic);
          identsProd.add(
              persona.getTipoIdentEntidad().getId() + " " + persona.getPersonaNrodocume());
        }
        log.info(
            "validarMaximoSolicitudesCrei For ext {} totalSolic:{}",
            listaPersonasProp.size(),
            totalSolic);
        if (totalSolic > numMaxSolCrei) {
          propNovalidos.add(String.join(",", identsProd));
        }
      }
      if (propNovalidos.isEmpty()) {
        MensajeCargaOUT respuesta =
            registrarLogValidacion(
                Boolean.TRUE, CasoUsoRNAEnum.CUR01282.getCodigo(), null, null, idSolicitud);
        if (respuesta.isExitoso()) {
          return new MensajeCargaOUT(Boolean.TRUE, null);
        } else {
          return respuesta;
        }
      } else {
        List<String> parametros = new ArrayList<>();
        parametros.add(String.join(",", propNovalidos));
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(
                Boolean.FALSE, CasoUsoRNAEnum.CUR01282.getCodigo(), MotivoRechazoPmvcEnum.IVACREI_VALIDAR_MAX_BENEFICIOS_PMVC.getCodigo(), parametros, idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarVigenciaRTM(String tipoModernizacionCodigo, String nroPlaca)
      throws ElementoNoEncontradoException {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constante.FORMATO_DDMMYYYSLASH);

    // consultar constante CANTIDAD_DIAS_RTM_PMVC = 5años
    int cantidadDiasRTM =
        Integer.parseInt(
            iComConstanteService.consultarConstanteValor(
                ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                ConstantesKeysPmvcEnum.CANTIDAD_DIAS_RTM_PMVC.toString()));

    // consultar constante NUMERO_DIAS_PMVC_RTM = 3años
    int cantidadDiasPMVCRTM =
        Integer.parseInt(
            iComConstanteService.consultarConstanteValor(
                ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                ConstantesKeysPmvcEnum.NUMERO_DIAS_PMVC_RTM.toString()));

    // obtener la fecha desde, la cual se obtiene al restarle al periodo de tiempo a la fecha de hoy
    LocalDate dateHoy = LocalDate.now();
    LocalDate datePasadoDiasRTM = dateHoy.minus(Period.ofDays(cantidadDiasRTM));

    Date fechaConsulta = FechaUtilidad.toDate(datePasadoDiasRTM);
    List<RevisionTecnoMecanicaDTO> listaElementosRTM =
        iConsultasAutomotorService.consultarRTMAprobada(
            nroPlaca, FechaUtilidad.convertirDateToStringddMMyyyy(fechaConsulta));
    if (listaElementosRTM == null || listaElementosRTM.isEmpty()) {
      // return fallido
      return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_VALORES_RTM_NULL);
    }

    // transformar objeto para cumplir el contrato del metodo
    List<RangoFecha> rangoDeFechasList = new ArrayList<>();
    for (RevisionTecnoMecanicaDTO e : listaElementosRTM) {
      if (e.getFechaVencimiento() != null && e.getFechaExpedicion() != null) {
        RangoFecha rangoFecha = new RangoFecha();

        LocalDate fechaI = LocalDate.parse(e.getFechaExpedicion(), formatter);
        if (fechaI.isBefore(datePasadoDiasRTM)) {
          rangoFecha.setFechaInicial(datePasadoDiasRTM);
        } else {
          rangoFecha.setFechaInicial(fechaI);
        }

        LocalDate fechaF = LocalDate.parse(e.getFechaVencimiento(), formatter);
        if (fechaF.isAfter(dateHoy)) {
          rangoFecha.setFechaFinal(dateHoy);
        } else {
          rangoFecha.setFechaFinal(fechaF);
        }
        rangoDeFechasList.add(rangoFecha);
      }
    }

    // calcular cantidad de dias activos
    int cantidadDiasActivos = FechaUtil.calcularDiasActivosRangosFecha(rangoDeFechasList);

    if (cantidadDiasActivos >= cantidadDiasPMVCRTM) {
      return new MensajeCargaOUT(Boolean.TRUE, null);
    }
    return new MensajeCargaOUT(Boolean.FALSE,  MessageFormat.format(
            ConstantesValidador.MSJ_SUMATORIA_MENOR_Y_NO_RECONOCIMIENTO_ECON, cantidadDiasPMVCRTM));
  }

  @Override
  public MensajeCargaOUT validarVigenciaAmparoVehXSoat(String tipoModernizacionCodigo, String placa)
      throws ErrorGeneralException {
    if (placa == null) {
      return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
    }
    try {
      // FB->1 Consulta constante
      int cantidadDiasSoatPost =
          Integer.parseInt(
              iComConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                  ConstantesKeysPmvcEnum.CANTIDAD_DIAS_SOAT_POSTULACION.toString()));
      int cantidadDiasSoat =
          Integer.parseInt(
              iComConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
                  ConstantesKeysPmvcEnum.NUMERO_DIAS_PMVC_SOAT.toString()));

      Date fechaSistema = new Date();
      Date fechaValidacion = FechaUtilidad.sumarDiasAFecha(fechaSistema, -cantidadDiasSoatPost);

      // FB->2 Consulta lista soat del vehiculo
      List<Seguro> listaSoats =
          consultasPolizaService.consultarSoatsByPlacaXFecha(
              FechaUtil.convertirDateToString(fechaValidacion), placa);
      List<Seguro> soatInicial =
          consultasPolizaService.consultarSoatsByPlacaXRangoFechas(
              FechaUtil.convertirDateToString(fechaSistema), placa);
      List<Seguro> soatFinal =
          consultasPolizaService.consultarSoatsByPlacaXRangoFechas(
              FechaUtil.convertirDateToString(fechaValidacion), placa);
      if (listaSoats == null) {
        listaSoats = new ArrayList<>();
      }
      if (soatFinal != null) {
        listaSoats.addAll(soatFinal);
      }
      if (soatInicial != null) {
        listaSoats.addAll(soatInicial);
      }

      MensajeCargaOUT mensajeCargaOut = new MensajeCargaOUT(Boolean.FALSE, null);
      if (!listaSoats.isEmpty()) {
        // FB->3,4,5 Calcular dias calendario
        List<RangoFecha> listaFechas = new ArrayList<>();
        for (Seguro soat : listaSoats) {
          RangoFecha rango = new RangoFecha();
          rango.setFechaInicial(FechaUtilidad.convertirStringToLocale(soat.getFechaInicio()));
          rango.setFechaFinal(FechaUtilidad.convertirStringToLocale(soat.getFechaVencimiento()));
          listaFechas.add(rango);
        }
        // FB->6 El sistema verifica que la sumatoria de días acumulados sea mayor al parámetro
        int cantidadDias = FechaUtil.calcularDiasActivosRangosFecha(listaFechas);

        if (cantidadDias >= cantidadDiasSoat) {
          mensajeCargaOut.setExitoso(Boolean.TRUE);
          mensajeCargaOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
          mensajeCargaOut.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
          mensajeCargaOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
        }
      }
      // FA->5.1  La consulta no arroja resultados - F.A 5.2 sumatoria de días acumulados es menor
      // al parámetro cantidadDiasSoat
      return mensajeCargaOut;
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  private List<Set<PersonaHQEntity>> obtenerPropietarios(String placa) {
    List<PropietarioEntity> propietarios =
        propietarioRepository.consultarPropietariosVehiculoPorPlaca(placa);
    List<Set<PersonaHQEntity>> personasPorPropietario = new ArrayList<>();
    for (PropietarioEntity propietarioEntidad : propietarios) {
      String tipoDocumento = propietarioEntidad.getPersonaHQEntidad().getTipoIdentEntidad().getId();
      String nroDocumento = propietarioEntidad.getPersonaHQEntidad().getPersonaNrodocume();
      String digitoVerficiacion = propietarioEntidad.getPersonaHQEntidad().getPersonaDigitveri();
      String tipoPersona = propietarioEntidad.getPersonaHQEntidad().getTipoPersona();
      Set<PersonaHQEntity> idPersonaPropietarios =
          new HashSet<>(personaHQRepository.obtenerPersonasActivas(tipoDocumento, nroDocumento));
      if (TiposPersonaEnum.PERSONA_JURIDICA.getValor().equals(tipoPersona)) {
        if (nroDocumento.length() > 9) {
          idPersonaPropietarios.addAll(
              personaHQRepository.obtenerPersonasActivas(
                  tipoDocumento, nroDocumento.substring(0, 9)));
        }
        if (digitoVerficiacion != null) {
          String nroDocumentoConDigVerif = nroDocumento + digitoVerficiacion;
          idPersonaPropietarios.addAll(
              personaHQRepository.obtenerPersonasActivas(tipoDocumento, nroDocumentoConDigVerif));
        }
      }
      personasPorPropietario.add(idPersonaPropietarios);
    }
    return personasPorPropietario;
  }

  public MensajeCargaOUT obtenerNumVehCargaPorProp(Long idPersona) throws ErrorGeneralException {
    try {
      ComConstanteEntity constEstadosVehPerm =
          iComConstanteService.consultarConstante(
              ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
              ConstantesValidador.CONST_ESTA_VEH_VAL_PROP);
      String[] estadosVehArray = constEstadosVehPerm.getValor().split(",");
      ComConstanteEntity constMinPesBrutVeh =
          iComConstanteService.consultarConstante(
              ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
              ConstantesKeysPmvcEnum.MINIMO_PESO_BRUTO_VEHICULAR.toString());
      MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT(Boolean.TRUE, null);
      mensajeCargaOUT.setContenido(
          propietarioRepository.obtenerNumVehCargaPorProp(
              idPersona,
              new ArrayList<>(List.of(estadosVehArray)),
              Integer.parseInt(constMinPesBrutVeh.getValor())));
      return mensajeCargaOUT;
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarAntiguedadVehiculo(Long idSolicitud) throws ErrorGeneralException {
    try {

      SolicitudProcesoCiudadanoEntity solicitud =
          iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
      if (solicitud == null) {
        return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.MSJ_VAL_SOLICITUD, idSolicitud.intValue()));
      }
      String placa = solicitud.getPlaca();
      if (placa == null) {
        return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.MSJ_VAL_PLACA, idSolicitud.intValue()));
      }

      LocalDateTime localDateTime =
          solicitud.getFechaRegistro().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
      String fechaCorte = localDateTime.format(FechaUtil.DATETIMEFORMATTER_ddMMyyyy);

      MensajeCargaOUT antiguedadRta = iAutomotorService.getAntiguedad(placa, fechaCorte);

      if (!antiguedadRta.isExitoso()) {
        return antiguedadRta;
      }

      long antiguedadVehiculo = (long) antiguedadRta.getContenido();

      String constante =
          iComConstanteService.consultarConstanteValor(
              ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
              ConstantesKeysPmvcEnum.ANTIGUEDAD_VEHICULO_POSTULACION.toString());
      long diasParametrizados = Long.parseLong(constante);

      if (antiguedadVehiculo >= diasParametrizados) {
        MensajeCargaOUT respuesta =
            registrarLogValidacion(Boolean.TRUE,
                    CasoUsoRNAEnum.CUR0585.getCodigo(), null, null, idSolicitud);
        if (respuesta.isExitoso()) {
          return new MensajeCargaOUT(Boolean.TRUE, null);
        } else {
          return respuesta;
        }
      } else {
        List<String> parametros = new ArrayList<>();
        parametros.add(placa);
        MensajeCargaOUT respuestaCausal =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0585.getCodigo(),
                MotivoRechazoPmvcEnum.PMVC_ANTIGUEDAD_VEHICULO_MENOR_PARAM.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
      }
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  @Override
  public MensajeCargaOUT validarMotivosCancelacionMIDesintegracionPMVC(
      String placa, Long nroTramite, Long nroSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    String motivoDesintegracion = null;
    String estadoCancelacion = null;
    List<String> estados = new ArrayList<>();
    estados.add(EstadosSolicitudPmvcEnum.ACEPTADA.getCodigo());

    ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
    consultaSolicitudPMVCIn.setPlaca(placa);
    consultaSolicitudPMVCIn.setEstados(estados);

    Automotor automotor = iAutomotorService.getByIdRegistro(nroTramite);
    if (automotor != null) {
      estadoCancelacion = automotor.getMotivoCancelacion();
    }

    SolicitudPMVCOut solicitudPMVCOut =
        iSolicitudPmvcService.getSolicitudPMVCPorPlaca(consultaSolicitudPMVCIn);
    if (solicitudPMVCOut != null) {
      List<CertificadoDesintegracionOut> certificados =
          certificadoDesintFisicaService.obtenerCertificadosPorPlaca(placa);
      for (CertificadoDesintegracionOut certificado : certificados) {
        if (EstadoDocumentosEnum.NO_UTILIZADO.getId().equals(certificado.getEstado())) {
          motivoDesintegracion = certificado.getMotivoDesintegracion();

          if (estadoCancelacion != null
              && !motivoDesintegracion.isEmpty()
              && (estadoCancelacion.equals(motivoDesintegracion))) {
            registrarLogValidacion(
                    Boolean.TRUE, CasoUsoRNAEnum.CUR01152.getCodigo(), null, null, nroSolicitud);
            return new MensajeCargaOUT(Boolean.TRUE, null);
          } else {
            List<String> parametros = new ArrayList<>();
            parametros.add(placa);
            MensajeCargaOUT respuestaCausal =
                registrarLogValidacion(Boolean.FALSE,
                    CasoUsoRNAEnum.CUR01152.getCodigo(),
                    MotivoRechazoPmvcEnum.PMVC_NO_ASOC_CERT_DESINT_EST_NO_UTILIZADO.getCodigo(),
                    parametros,
                    nroSolicitud);
            return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
          }
        } else {
          List<String> parametros = new ArrayList<>();
          parametros.add(placa);
          MensajeCargaOUT respuestaCausal =
              registrarLogValidacion(Boolean.FALSE,
                  CasoUsoRNAEnum.CUR01152.getCodigo(),
                  MotivoRechazoPmvcEnum.PMVC_MOT_CANCELAC_DIF_DESINTEGRACION.getCodigo(),
                  parametros,
                  nroSolicitud);
          return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
        }
      }
    }
    return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_VAL_DESINTEGRACION);
  }

  @Override
  public MensajeCargaOUT validarTransformacion(Long idSolicitud, String placa)
      throws ErrorGeneralException {
    if (idSolicitud == null || placa == null){
      return new MensajeCargaOUT(Boolean.FALSE, ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
    }

    try {
      MensajeCargaOUT rtaValidarTransformacionCarroceria =
          validarTransformacionCarroceria(placa, idSolicitud);
      if (rtaValidarTransformacionCarroceria != null) {
        return rtaValidarTransformacionCarroceria;
      }

      MensajeCargaOUT rtaExisteTramiteTransformacion =
          existeTramiteTransformacionNuevaCarroceria(placa, idSolicitud);
      if (rtaExisteTramiteTransformacion != null) {
        return rtaExisteTramiteTransformacion;
      }

      MensajeCargaOUT rtaValidarModelo = validarModelo(placa, idSolicitud);
      if (rtaValidarModelo != null) {
        return rtaValidarModelo;
      }

      MensajeCargaOUT rtaValidarBlindaje = validarBlindaje(placa, idSolicitud);
      if (rtaValidarBlindaje != null) {
        return rtaValidarBlindaje;
      }

      MensajeCargaOUT respuesta =
          registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0578.getCodigo(), null, null, idSolicitud);
      if (respuesta.isExitoso()) {
        return new MensajeCargaOUT(Boolean.TRUE, null);
      } else {
        return respuesta;
      }
    } catch (Exception e) {
      log.info(ConstantesValidador.ERROR_VALIDACION, e);
      throw new ErrorGeneralException(
          ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION);
    }
  }

  private MensajeCargaOUT validarTransformacionCarroceria(String placa, Long idSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    TramitesVehiculoIn tramitesVehiculoIn = new TramitesVehiculoIn();
    tramitesVehiculoIn.setPlaca(placa);
    tramitesVehiculoIn.setIdTipoTramite(TramitesEnum.TRANSFORMACION.getId());
    tramitesVehiculoIn.setEstado(ConstantesValidador.APROBADO);

    String fechaTransFormPostulacion =
        iComConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_TRANSFORMACION_POSTULACION.toString());

    tramitesVehiculoIn.setFechaDesde(fechaTransFormPostulacion);

    List<TramitesVehiculoOut> tramitesVehiculo =
        iTramiteService.consultarTramitesVehiculo(tramitesVehiculoIn);

    for (TramitesVehiculoOut tramiteVehiculo : tramitesVehiculo) {
      List<DetalleTramiteTransformacionOut> detallesTransformacion =
          iTramiteService.detalleTramiteTransformacion(tramiteVehiculo.getIdTramite());
      for (DetalleTramiteTransformacionOut detalle : detallesTransformacion) {
        if (detalle
            .getTipoTransformacionNombre()
            .equals(ConstantesValidador.TIPO_TRANSFORM_CAMBIO_CARROCERIA)) {
          List<String> parametros = new ArrayList<>();
          parametros.add(placa);
          parametros.add(fechaTransFormPostulacion);
          MensajeCargaOUT respuestaLogValida =
              registrarLogValidacion(Boolean.FALSE,
                  CasoUsoRNAEnum.CUR0578.getCodigo(),
                  MotivoRechazoPmvcEnum.PMVC_TRANSFORMACION_CARROCERIA_RESTRINGIDA.getCodigo(),
                  parametros,
                  idSolicitud);
          return new MensajeCargaOUT(Boolean.FALSE, respuestaLogValida.getDescripcionRespuesta());
        }
      }
    }
    return null;
  }

  public MensajeCargaOUT existeTramiteTransformacionNuevaCarroceria(String placa, Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    String fechaTransFormPostulacion =
        iComConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_TRANSFORMACION_POSTULACION.toString());
    TrasautomEntity trasautomEntidad = trasAutomRepository.consultarPlaca(placa);
    if (trasautomEntidad != null) {
      String fechaInicio =
          FechaUtilidad.convertirDateToString(trasautomEntidad.getTrasautomFechinici());
      Date fechaInicioTrasautom = FechaUtilidad.convertirStringToDate(fechaInicio);
      Date fechaPostulacion = FechaUtilidad.convertirStringToDate(fechaTransFormPostulacion);
      if (trasautomEntidad.getTrasautomTipotransNombre().equals("CAMBIO CARROCERIA")
          && trasautomEntidad.getTrasautomEstadoNombre().equals("ACTIVO")
          && fechaInicioTrasautom.after(fechaPostulacion)) {
        Automotor automotor =
            iAutomotorService.getByIdRegistro(trasautomEntidad.getTrasautomAutomotorNroregveh());
        List<CarroceriaRestringidaEntity> restringidaEntidad =
            carroceriaRestringidaRepository.listaConsultarIdCarroceria(
                automotor.getTipoCarroceria().getId());
        if (restringidaEntidad != null && !restringidaEntidad.isEmpty()) {
          List<String> parametros = new ArrayList<>();
          parametros.add(placa);
          parametros.add(fechaTransFormPostulacion);
          MensajeCargaOUT respuestaLogValida =
              registrarLogValidacion(Boolean.FALSE,
                  CasoUsoRNAEnum.CUR0578.getCodigo(),
                  MotivoRechazoPmvcEnum.PMVC_TRANSFORMACION_NUEVA_CARROCERIA.getCodigo(),
                  parametros,
                  idSolicitud);
          return new MensajeCargaOUT(Boolean.FALSE, respuestaLogValida.getDescripcionRespuesta());
        }
      }
    }
    return null;
  }

  /**
   * CUR0582- Validar antigüedad del propietario del vehículo para PMVC
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   * @throws ErrorGeneralException error aplicación
   * @throws ElementoNoEncontradoException elemento no encontrado
   */
  @Override
  public MensajeCargaOUT validarAntiguedadPropietario(Long idSolicitud) throws ErrorGeneralException, ElementoNoEncontradoException {
    boolean valido = false;
    Integer codigoCausal = null;
    List<String> parametros = new ArrayList<>();
    //FB->1 Consulta placa FECHA>>>>

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
            iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);

    if (Objects.isNull(solicitudCiudadano)) {
      return new MensajeCargaOUT(Boolean.FALSE, MessageFormat.format(ConstantesValidador.MSJ_VAL_SOLICITUD, idSolicitud.intValue()));
    }

    if (solicitudCiudadano.getPlaca() == null) {
      codigoCausal = MotivoRechazoPmvcEnum.SOLICITUD_SIN_PLACA.getCodigo();
      parametros.add(idSolicitud.toString());
      MensajeCargaOUT respuestaCausal = registrarLogValidacion(valido, CasoUsoRNAEnum.CUR0582.getCodigo(), codigoCausal, parametros, idSolicitud);
      return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
    }

    Automotor automotor = iAutomotorService.getByPlaca(solicitudCiudadano.getPlaca());
    if (automotor != null) {
      //FB->2 Consultar propietarios activos
      valido = ejecutarValidacionesPropietarios(idSolicitud, automotor.getNroRegistro(), automotor.getPlaca(), solicitudCiudadano);
      log.info("Valido: " + valido);

      if (valido) {
        registrarLogValidacion(Boolean.TRUE, CasoUsoRNAEnum.CUR0582.getCodigo(), codigoCausal, null, idSolicitud);
        return new MensajeCargaOUT(Boolean.TRUE, null);
      }
    } else {
      codigoCausal = MotivoRechazoPmvcEnum.CONSULTA_VEHICULO_POR_PLACA.getCodigo();
      parametros.add(solicitudCiudadano.getPlaca());
      MensajeCargaOUT respuestaCausal = registrarLogValidacion(valido, CasoUsoRNAEnum.CUR0582.getCodigo(), codigoCausal, parametros, idSolicitud);
      return new MensajeCargaOUT(Boolean.FALSE, respuestaCausal.getDescripcionRespuesta());
    }
    return new MensajeCargaOUT(Boolean.FALSE, null);
  }

  /**
   * Funcion para realizar las validaciones de los propietarios
   *
   * @param idvehiculo Identificador del vehículo
   * @param placa Placa
   * @param solicitudCiudadano Solicitud del ciudadano
   * @return boolean
   */
  private boolean ejecutarValidacionesPropietarios(Long solicitud, Long idvehiculo, String placa, SolicitudProcesoCiudadanoEntity solicitudCiudadano) throws ErrorGeneralException, ElementoNoEncontradoException {
    boolean valido = false;
    //FB->2 Consulta los propietario activos
    List<Propietario> listarPropietarios = iPropietarioService.consularPropietariosVehiculo(idvehiculo);
    if (listarPropietarios != null && !listarPropietarios.isEmpty()) {
      valido = true;
      //FB->3 Valida que todos esten activos como persona
      valido = validarPropietariosActivosPersona(listarPropietarios, placa, solicitudCiudadano.getId(), valido);
      //FB->4 Validacion de propietario que hizo la solicitud
      valido = validarPersonaSolicitud(listarPropietarios, solicitudCiudadano, placa, solicitudCiudadano.getId(), valido);
      //FB->5 y 6 Validar antiguedad de cada propietario, dias calculados
      valido = validarDiasAntiguedadPropiedad(listarPropietarios, solicitudCiudadano.getFechaRegistro(), placa, solicitudCiudadano.getId(), valido);
    } else {
      List<String> parametros = new ArrayList<>();
      //FA->5.1 No tiene propietarios registrados
      Integer codigoCausal = MotivoRechazoPmvcEnum.PROPIETARIOS_NO_REGISTRADOS.getCodigo();
      parametros.add(solicitudCiudadano.getPlaca());
      registrarLogValidacion(valido, CasoUsoRNAEnum.CUR0582.getCodigo(), codigoCausal, parametros, solicitud);
    }
    return valido;
  }

  /**
   * Función que permite validar si todos los propietarios están activos o no
   *
   * @param listaPropietarios Listado de propietarios
   * @param placa Placa
   * @param solicitud Solicitud
   * @param valido bandera que lleva el control de la validación global
   */
  private boolean validarPropietariosActivosPersona(List<Propietario> listaPropietarios, String placa, final Long solicitud, boolean valido) throws ErrorGeneralException {
    //FB->3 Valida que todos esten activos como persona
    if (valido) {
      List<String> paremetros = new ArrayList<>();
      int cont = 0;
      StringBuilder mensaje = new StringBuilder();
      for (Propietario propietario : listaPropietarios) {
        if (EstadosPersonaEnum.ACTIVA.getCodigo().equals(propietario.getPersonaHQ().getEstado())) {
          cont++;
        } else {
          mensaje.append(propietario.getPersonaHQ().getTipoDocumento()).append(" ").append(propietario.getPersonaHQ().getNumeroDocumento()).append(",");
        }
      }
      valido = cont == listaPropietarios.size();

      if (!valido) {
        //FA->5.2 Propietario diferente a activo en persona
        paremetros.add(mensaje.toString());
        paremetros.add(placa);
        registrarLogValidacion(valido, CasoUsoRNAEnum.CUR0582.getCodigo(), MotivoRechazoPmvcEnum.PROPIETARIOS_ACTIVOS.getCodigo(), paremetros, solicitud);
      }
    }
    return valido;
  }

  /**
   * Funcion para validar si unos de los propietarios fue quien hizo la
   * solicitud
   *
   * @param listaPropietarios Listado de propietarios
   * @param solicitudCiudadano Solicitud del ciudadano
   * @param placa Placa
   * @param solicitud Solicitud
   * @param valido bandera que lleva el control de la validacion global
   */
  private boolean validarPersonaSolicitud(List<Propietario> listaPropietarios, SolicitudProcesoCiudadanoEntity solicitudCiudadano, String placa, final Long solicitud, boolean valido) throws ErrorGeneralException {
    if (valido) {
      valido = false;
      List<String> parametros = new ArrayList<>();
      if (solicitudCiudadano.getPersonaCrei() != null) {
        //FB->4 Validar que alguno de los propietarios hizo la solicitud
        for (Propietario propietario : listaPropietarios) {
          if (solicitudCiudadano.getPersonaCrei() != null && solicitudCiudadano.getPersonaCrei().getNumeroDoc().equals(propietario.getPersonaHQ().getNumeroDocumento())
                  && solicitudCiudadano.getPersonaCrei().getTipoDoc().equals(propietario.getPersonaHQ().getTipoDocumento())) {
            valido = true;
            break;
          }
        }
      }
      if (!valido) {
        //FA->5.3 Propietarios no corresponden con los de la solicitud
        parametros.add(placa);
        registrarLogValidacion(valido, CasoUsoRNAEnum.CUR0582.getCodigo(), MotivoRechazoPmvcEnum.PROPIETARIO_NO_CORRESPONDE_PMVC.getCodigo(), parametros, solicitud);
      }
    }
    return valido;
  }

  /**
   * Funcion para validar la antiguedad de propiedad para cada uno de los
   * propietarios
   *
   * @param listaPropietarios Listado de propietarios
   * @param placa Placa
   * @param solicitud Solicitud
   * @param valido bandera que lleva el control de la validacion global
   */
  private boolean validarDiasAntiguedadPropiedad(List<Propietario> listaPropietarios, Date fechaRegistro, String placa, final Long solicitud, boolean valido) throws ErrorGeneralException, ElementoNoEncontradoException {
    StringBuilder mensaje = new StringBuilder();
    int dias = 0;
    if (valido) {
      List<String> parametros = new ArrayList<>();
      String constante = iComConstanteService.consultarConstanteValor(ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION, ConstantesValidador.DIAS_ANTIGUEDAD_PROPIETARIO);
      if (constante != null) {
        dias = Integer.parseInt(constante);
        for (Propietario propietario : listaPropietarios) {
          Date fechaPropiedad = FechaUtilidad.convertirStringToDateBD(propietario.getFechaInicioPropiedad());
          int diasPropiedad = FechaUtilidad.diferenciaDeDosFechasEnDias(fechaRegistro, fechaPropiedad);
          if (diasPropiedad < dias) {
            valido = false;
            mensaje.append(propietario.getPersonaHQ().getTipoDocumento()).append(" ").append(propietario.getPersonaHQ().getNumeroDocumento()).append(",");
          }
        }
      } else {
        log.info("La constante {} no se encuentra parametrizada en el sistema ", ConstantesValidador.DIAS_ANTIGUEDAD_PROPIETARIO);
        valido = false;
      }
      if (!valido) {
        //FA->5.4 Antiguedad de los propietarios inferior a la requerida
        parametros.add(mensaje.toString());
        parametros.add(placa);
        parametros.add(Integer.toString(dias));
        registrarLogValidacion(valido, CasoUsoRNAEnum.CUR0582.getCodigo(), MotivoRechazoPmvcEnum.ANIOS_ANTIGUEDAD_PROPIETARIOS.getCodigo(), parametros, solicitud);
      }
    }
    return valido;
  }

  private MensajeCargaOUT validarModelo(String placa, Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    Automotor automotor = iAutomotorService.getByPlaca(placa);
    String fechaModeloPostulacion =
        iComConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_MODELO_POSTULACION.toString());
    if (automotor.getModelo() > Short.parseShort(fechaModeloPostulacion)) {
      List<String> parametros = new ArrayList<>();
      parametros.add(placa);
      parametros.add(fechaModeloPostulacion);
      MensajeCargaOUT respuestaLogValida =
          registrarLogValidacion(Boolean.FALSE,
              CasoUsoRNAEnum.CUR0578.getCodigo(),
              MotivoRechazoPmvcEnum.PMVC_MODELO_MAYOR_PARAM.getCodigo(),
              parametros,
              idSolicitud);
      return new MensajeCargaOUT(Boolean.FALSE, respuestaLogValida.getDescripcionRespuesta());
    }
    return null;
  }

  private MensajeCargaOUT validarBlindaje(String placa, Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    String validarBlindaje =
        iComConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.VALIDAR_BLINDAJE_POSTERIOR_POSTULACION.toString());
    if (ConstantesValidador.VALOR_SI.equals(validarBlindaje)) {
      TramitesVehiculoIn tramBlindIn = new TramitesVehiculoIn();
      tramBlindIn.setPlaca(placa);
      tramBlindIn.setIdTipoTramite(TramitesEnum.CAMBIO_BLINDAJE.getId());
      tramBlindIn.setEstado(ConstantesValidador.APROBADO);

      String fechaBlindajePostulacion =
          iComConstanteService.consultarConstanteValor(
              ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
              ConstantesKeysPmvcEnum.FECHA_BLINDAJE_POSTULACION.toString());

      tramBlindIn.setFechaDesde(fechaBlindajePostulacion);

      List<TramitesVehiculoOut> tramitesBlindaje =
          iTramiteService.consultarTramitesVehiculo(tramBlindIn);
      if (tramitesBlindaje != null && !tramitesBlindaje.isEmpty()) {
        List<String> parametros = new ArrayList<>();
        parametros.add(placa);
        parametros.add(fechaBlindajePostulacion);
        MensajeCargaOUT respuestaLogValida =
            registrarLogValidacion(Boolean.FALSE,
                CasoUsoRNAEnum.CUR0578.getCodigo(),
                MotivoRechazoPmvcEnum.PMVC_BLINDAJE_POSTULACION_SUPERIOR.getCodigo(),
                parametros,
                idSolicitud);
        return new MensajeCargaOUT(Boolean.FALSE, respuestaLogValida.getDescripcionRespuesta());
      }
    }
    return null;
  }

  private boolean validarInformacionFTH(Long idvehiculo, String valor)
      throws ErrorGeneralException {
    // FB->3 Consulta fth chasis
    Integer pbv = 0;
    boolean valido = false;
    ConsultarFTHOut consultarFTHOut = iFthService.consultarFTHVehiculoXTipoFth(idvehiculo, "1");
    if (consultarFTHOut != null
        && consultarFTHOut.getFichas() != null
        && !consultarFTHOut.getFichas().isEmpty()) {
      // FB->4Se consulta el PBV item 82
      ConsultarFTHConItemsIn consultarFTHConItemsIn = new ConsultarFTHConItemsIn();
      consultarFTHConItemsIn.setNumero(consultarFTHOut.getFichas().get(0).getNumero());
      consultarFTHConItemsIn.setItemsFTH(Collections.singletonList(82L));
      ConsultarFTHIContemsOut consultarFTHIContemsOut =
          iFthService.consultarFTHConItems(consultarFTHConItemsIn);
      valido = isValidoPBV(idvehiculo, valor, consultarFTHIContemsOut);
    } else {
      // FB->5.2 No tiene fth de chasis, se consulta PBV del RNA
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut =
          iInfoTecnicaAutomService.consultarInfoTecnica(idvehiculo);
      if (consultarInfoTecnicaOut != null && consultarInfoTecnicaOut.getPeso() != null) {
        pbv = consultarInfoTecnicaOut.getPeso();
        if (pbv > Integer.parseInt(valor)) {
          valido = true;
        }
      }
    }
    return valido;
  }

  private boolean isValidoPBV(
      Long idvehiculo, String valor, ConsultarFTHIContemsOut consultarFTHIContemsOut)
      throws ErrorGeneralException {
    boolean valido = false;
    Integer pbv;
    if (consultarFTHIContemsOut != null
        && consultarFTHIContemsOut.getItemsFTH() != null
        && !consultarFTHIContemsOut.getItemsFTH().isEmpty()) {
      pbv = Integer.parseInt(consultarFTHIContemsOut.getItemsFTH().get(0).getValor());
      if (pbv > Integer.parseInt(valor)) {
        valido = true;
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
}
