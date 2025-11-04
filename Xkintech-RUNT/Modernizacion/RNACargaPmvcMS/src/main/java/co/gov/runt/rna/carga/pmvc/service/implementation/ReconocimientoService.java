package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.automotor.jpa.repository.AutomotorRepository;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.AutomotorEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.dto.ArchivoAdjuntoDTO;
import co.gov.runt.rna.carga.pmvc.dto.DatosPropietarioDTO;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.dto.TipoDocumentoOutDTO;
import co.gov.runt.rna.carga.pmvc.jpa.repository.HomologacionTipoCancelacionRespository;
import co.gov.runt.rna.carga.pmvc.library.dto.CambioEstadoPMVCIn;
import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.InformacionBancariaDTO;
import co.gov.runt.rna.carga.pmvc.library.enums.CasosUsoPmvcEnum;
import co.gov.runt.rna.carga.pmvc.library.service.ICambiarEstadoService;
import co.gov.runt.rna.carga.pmvc.service.*;
import co.gov.runt.rna.carga.pmvc.service.IReconocimientoEconoService;
import co.gov.runt.rna.carga.pmvc.service.IReconocimientoEconomicoService;
import co.gov.runt.rna.carga.pmvc.service.ITrazabilidadService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.dto.DocumentosIn;
import co.gov.runt.rna.carga.utilidades.enums.EstadosCodigoDescripcionPmvcEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.service.IComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.IDocumentoService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;
import co.gov.runt.utilidades.model.trazaModel.TrazaUsuarioInDTO;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
/**
 * Clase que implementa las funcionalidades de la interfaz
 * IReconocimientoEconomicoService
 *
 * @author David Pinillos
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReconocimientoService implements IReconocimientoEconoService {

  private final IDocumentoService iDocumentoService;
  private final InformacionUsuario informacionUsuario;
  private final AutomotorRepository automotorRepository;
  private final ModernizacionService modernizacionService;
  private final IComConstanteService iComConstanteService;
  private final ITrazabilidadService iTrazabilidadService;
  private final ICambiarEstadoService iCambiarEstadoService;
  private final IServicioConsultaService iServicioConsultaService;
  private final IInformacionBancariaService iInformacionBancariaService;
  private final IReconocimientoEconomicoService iReconocimientoEconomicoService;
  private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  private final HomologacionTipoCancelacionRespository homologacionTipoCancelacionRespository;

  @Override
  public MensajeCargaOUT registrarReconomientoEcono(
      DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO) {
    DatosSolicitudReconoEconoDTO datosSolicitud = new DatosSolicitudReconoEconoDTO();
    datosSolicitud.setIpRegistro(informacionUsuario.getIp());
    datosSolicitud.setUsuarioRegistra(informacionUsuario.getNumDocUsuario());
    datosSolicitud.setSolicitud(datosSolicitudReconoEconoDTO.getSolicitud());
    List<DatosPropietarioDTO> listPropiestarios = new ArrayList<>();
    for (DatosPropietarioDTO p : datosSolicitudReconoEconoDTO.getListaPropietarios()) {

      DatosPropietarioDTO datosPropietarioDTO = new DatosPropietarioDTO();
      datosPropietarioDTO.setIdBanco(p.getIdBanco());
      datosPropietarioDTO.setIdCuenta(p.getIdCuenta());
      datosPropietarioDTO.setNumeroCuenta(p.getNumeroCuenta());
      datosPropietarioDTO.setNumeroDocumentoPropietario(p.getNumeroDocumentoPropietario());
      datosPropietarioDTO.setPorcentaje(p.getPorcentaje());
      datosPropietarioDTO.setTipoDocumentoPropietario(p.getTipoDocumentoPropietario());
      datosPropietarioDTO.setEmail(p.getEmail());
      List<DatosArchivoReconoEconoDTO> listArchivos = guardarArchivosAdjuntos(
          p.getListArchivo(),
          datosSolicitudReconoEconoDTO,
          p.getTipoDocumentoPropietario() + "_" + p.getNumeroDocumentoPropietario());
      datosPropietarioDTO.setListArchivo(listArchivos);
      listPropiestarios.add(datosPropietarioDTO);
    }
    datosSolicitud.setListaPropietarios(listPropiestarios);
    MensajeCargaOUT salida = iReconocimientoEconomicoService.registrarSolicitudReconocimiento(datosSolicitud);

    if (CodigoRespuestaEnum.EXITOSO.toString().equals(salida.getCodigoRespuesta())) {
      registrarTrazaUsuario(CodigoRespuestaEnum.EXITOSO, datosSolicitudReconoEconoDTO, true);
    } else {
      registrarTrazaUsuario(CodigoRespuestaEnum.FALLIDO, datosSolicitudReconoEconoDTO, true);
    }
    return salida;
  }

  @Override
  public MensajeCargaOUT consultarAdjuntosSolicitud(Long solicitud) {
    MensajeCargaOUT salida = new MensajeCargaOUT(Boolean.FALSE, null);
    int cantidadAnexos = 0;
    salida.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
    Optional<SolicitudProcesoCiudadanoEntity> solicitudProcesoCiudadano = solicitudProcesoCiudadanoRepository
        .findById(solicitud);
    List<ArchivoAdjuntoDTO> anexosAux = modernizacionService.consultarAdjuntosSolicitud(CasosUsoPmvcEnum.CUR01129.toString(), null,
        solicitudProcesoCiudadano.map(solicitudProceso -> solicitudProceso.getSubTipoProceso().getCodigo())
            .orElse(null),
        null);

    if (anexosAux != null) {
      TipoDocumentoOutDTO tipoDocumentoOutDTO = new TipoDocumentoOutDTO();
      List<ArchivoAdjuntoDTO> listDocumentos = new ArrayList<>();
      for (ArchivoAdjuntoDTO anexo : anexosAux) {
        listDocumentos.add(ArchivoAdjuntoDTO.builder()
            .id(anexo.getTipoAnexo().getId().intValue())
            .nombre(anexo.getTipoAnexo().getNombre())
            .opcional(anexo.isOpcional())
            .pedirPorPropietario(anexo.isPedirPorPropietario())
            .tamano(anexo.getTamano())
            .extension(anexo.getExtension())
            .msjInformativo(anexo.getMsjInformativo()).cantidad(anexo.getCantidad())
            .build());
        cantidadAnexos++;
      }
      tipoDocumentoOutDTO.setCantidadAnexo(cantidadAnexos);
      tipoDocumentoOutDTO.setListDocumento(listDocumentos);
      salida.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
      salida.setExitoso(Boolean.TRUE);
      salida.setContenido(tipoDocumentoOutDTO);
    }
    return salida;
  }

  @Override
  public List<InformacionBancariaDTO> consultarReconoEcono(Long idSolicitud) {
    log.info("Se procederá a consultar los datos de la solicitud {}", idSolicitud);
    List<InformacionBancariaDTO> reconocimientos = iInformacionBancariaService
        .obtenerInformacionCuentasPropietarios(idSolicitud);
    List<InformacionBancariaDTO> auxiliar = new ArrayList<>();

    for (InformacionBancariaDTO rec : reconocimientos) {
      rec.setAnexos(iServicioConsultaService.consultarArchivosReconocimiento(rec.getIdInfoBancaria()));
      auxiliar.add(rec);
    }

    log.info("Datos finales de la consulta {}", auxiliar);
    return auxiliar;
  }

  @Override
  public MensajeCargaOUT validarTipoCancelacion(Long solicitud) {
    MensajeCargaOUT salida = new MensajeCargaOUT(Boolean.FALSE, null);
    salida.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());

    Optional<SolicitudProcesoCiudadanoEntity> solicitudProcesoCiudadano = solicitudProcesoCiudadanoRepository
        .findById(solicitud);
    AutomotorEntity automotor = automotorRepository
        .findByPlaca(solicitudProcesoCiudadano.map(SolicitudProcesoCiudadanoEntity::getPlaca).orElse(null));
    if (automotor.getMotivoCancelacion() != null && solicitudProcesoCiudadano.isPresent()) {
      Integer validacion = homologacionTipoCancelacionRespository.findMotivo(automotor.getMotivoCancelacion(),
          solicitudProcesoCiudadano.get().getSubTipoProceso().getId());
      if (validacion != null) {
        salida.setExitoso(Boolean.TRUE);
        salida.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      } else {
        salida.setMensaje(ConstantesPmvc.MSJ_MOTIVO_CANCELACION_DIF);
      }
    } else {
      salida.setMensaje(ConstantesPmvc.MSJ_MOTIVO_CANCELACION_DIF);
    }
    return salida;
  }

  @Override
  public MensajeCargaOUT actualizarReconomientoEcono(DatosSolicitudReconoEconoDTO datosReconocimiento) {
    DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO = new DatosSolicitudReconoEconoDTO();
    datosSolicitudReconoEconoDTO.setIpRegistro(informacionUsuario.getIp());
    datosSolicitudReconoEconoDTO.setUsuarioRegistra(informacionUsuario.getNumDocUsuario());
    datosSolicitudReconoEconoDTO.setSolicitud(datosReconocimiento.getSolicitud());
    datosSolicitudReconoEconoDTO.setEstadoAnterior(datosReconocimiento.getEstadoAnterior());

    List<DatosPropietarioDTO> listPropietarios = new ArrayList<>();

    for (DatosPropietarioDTO p : datosReconocimiento.getListaPropietarios()) {
      DatosPropietarioDTO datosPropietarioDTO = new DatosPropietarioDTO();
      datosPropietarioDTO.setIdBanco(p.getIdBanco());
      datosPropietarioDTO.setIdCuenta(p.getIdCuenta());
      datosPropietarioDTO.setNumeroCuenta(p.getNumeroCuenta());
      datosPropietarioDTO.setNumeroDocumentoPropietario(p.getNumeroDocumentoPropietario());
      datosPropietarioDTO.setPorcentaje(p.getPorcentaje());
      datosPropietarioDTO.setTipoDocumentoPropietario(p.getTipoDocumentoPropietario());
      datosPropietarioDTO.setEmail(p.getEmail());
      List<DatosArchivoReconoEconoDTO> listArchivos = guardarArchivosAdjuntos(
          p.getListArchivo(), datosReconocimiento,
          p.getTipoDocumentoPropietario() + "_" + p.getNumeroDocumentoPropietario());
      datosPropietarioDTO.setListArchivo(listArchivos);
      listPropietarios.add(datosPropietarioDTO);
    }

    datosSolicitudReconoEconoDTO.setListaPropietarios(listPropietarios);
    MensajeCargaOUT salida = iReconocimientoEconomicoService
        .actualizarSolicitudReconocimiento(datosSolicitudReconoEconoDTO);

    if (CodigoRespuestaEnum.EXITOSO.toString().equals(salida.getCodigoRespuesta())) {
      salida.setExitoso(Boolean.TRUE);
      registrarTrazaUsuario(CodigoRespuestaEnum.EXITOSO, datosReconocimiento, false);
      EstadosCodigoDescripcionPmvcEnum estadoAnteriorConstante = EstadosCodigoDescripcionPmvcEnum
          .getEnumByNombreEstado(datosReconocimiento.getEstadoAnterior());

      cambiarEstadoSolicitud(datosReconocimiento.getSolicitud(), informacionUsuario.getNumDocUsuario(),
          estadoAnteriorConstante.getCodigoDescripcion(), null);
    } else {
      salida.setExitoso(Boolean.FALSE);
      registrarTrazaUsuario(CodigoRespuestaEnum.FALLIDO, datosReconocimiento, false);
    }
    return salida;
  }

  private void cambiarEstadoSolicitud(final Long idSolicitud, final String idUser, final String CodigoEstado,
      String mensaje) {
    try {
      CambioEstadoPMVCIn cambioEstadoPMVCIn = new CambioEstadoPMVCIn();
      cambioEstadoPMVCIn.setCodigoEstado(CodigoEstado);
      cambioEstadoPMVCIn.setIdSolicitud(idSolicitud);
      cambioEstadoPMVCIn.setDescripcion(mensaje);
      cambioEstadoPMVCIn.setIdUsuario(idUser);
      iCambiarEstadoService.cambiarEstado(cambioEstadoPMVCIn);
    } catch (Exception e) {
      log.info("Error al cambiar el estado de la solicitud, error {} {}", idSolicitud, e.getMessage());
    }
  }

  private List<DatosArchivoReconoEconoDTO> guardarArchivosAdjuntos(
      List<DatosArchivoReconoEconoDTO> listaArchivos,
      DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoOutDTO,
      String propietario) {
    List<DatosArchivoReconoEconoDTO> listArchivos = new ArrayList<>();
    if (listaArchivos != null && datosSolicitudReconoEconoOutDTO != null) {

      try {
        String urlBase = iComConstanteService
            .consultarConstanteValor(
                ConstantesPmvc.GRUPO_SERVICIOS_CIUD, ConstantesPmvc.CONSTANTE_PMVC_FILE_SYSTEM);
        StringBuilder path = new StringBuilder();
        path.append(urlBase)
            .append(ConstantesPmvc.validarPathSistemaOperativo())
            .append(ConstantesPmvc.PATH_RECONOCIMIENTO_ECONOMICO)
            .append(ConstantesPmvc.validarPathSistemaOperativo())
            .append(datosSolicitudReconoEconoOutDTO.getSolicitud().toString());

        path.append(ConstantesPmvc.validarPathSistemaOperativo());
        DatosArchivoReconoEconoDTO datosArchivoReconoEconoDTO = new DatosArchivoReconoEconoDTO();
        for (DatosArchivoReconoEconoDTO archivoAdjuntoDTO : listaArchivos) {

          String pathFinal = path.toString()
              + ConstantesPmvc.validarPathSistemaOperativo()
              + propietario
              + ConstantesPmvc.validarPathSistemaOperativo();

          int index = archivoAdjuntoDTO.getNombreArchivo().indexOf(".");
          datosArchivoReconoEconoDTO.setExtensionArchivo(
              archivoAdjuntoDTO.getNombreArchivo().substring(index));
          datosArchivoReconoEconoDTO.setNombreArchivo(archivoAdjuntoDTO.getNombreArchivo());
          datosArchivoReconoEconoDTO.setPathArchivo(
              pathFinal + archivoAdjuntoDTO.getNombreArchivo());
          datosArchivoReconoEconoDTO.setIdAnexo(archivoAdjuntoDTO.getIdAnexo());
          datosArchivoReconoEconoDTO.setSubTipoProceso(
              datosSolicitudReconoEconoOutDTO.getIdProceso());

          listArchivos.add(datosArchivoReconoEconoDTO);

          DocumentosIn documentosIn = new DocumentosIn();
          documentosIn.setArchivoBase64(archivoAdjuntoDTO.getContenido());
          documentosIn.setNombreArchivo(archivoAdjuntoDTO.getNombreArchivo());
          documentosIn.setPath(pathFinal);

          iDocumentoService.guardarDocumento(documentosIn);
        }
        return listArchivos;
      } catch (NumberFormatException | ElementoNoEncontradoException e) {
        log.info("Error al guardar los archivos adjuntos, error  {}", e.getMessage());
      }
    }
    return listArchivos;
  }

  private void registrarTrazaUsuario(
      CodigoRespuestaEnum resultado,
      DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoOutDTO,
      boolean nuevo) {

    Optional<SolicitudProcesoCiudadanoEntity> solicitudProcesoCiudadano = solicitudProcesoCiudadanoRepository.findById(
        datosSolicitudReconoEconoOutDTO.getSolicitud());

    TrazaUsuarioInDTO trazaUsuarioInDTO = new TrazaUsuarioInDTO();
    trazaUsuarioInDTO.setAccion(ConstantesPmvc.REGISTRO);

    if (nuevo) {
      trazaUsuarioInDTO.setDescripcion(
          MessageFormat.format(
              ConstantesPmvc.DESC_REGISTRO_RECONO_ECONO,
              solicitudProcesoCiudadano
                  .map(
                      solicitudProcesoCiudadanoEntity -> solicitudProcesoCiudadanoEntity.getId().toString())
                  .orElse("")));
      trazaUsuarioInDTO.setFuncionalidad(CasosUsoPmvcEnum.CUR01129.toString());
    } else {
      trazaUsuarioInDTO.setDescripcion(
          MessageFormat.format(
              ConstantesPmvc.DESC_ACTUALIZACION_RECONO_ECONO,
              solicitudProcesoCiudadano.map(solicitud -> solicitud.getId().toString()).orElse(""),
              solicitudProcesoCiudadano
                  .map(solicitud -> solicitud.getPersonaCrei().getTipoDoc())
                  .orElse(""),
              solicitudProcesoCiudadano
                  .map(solicitud -> solicitud.getPersonaCrei().getNumeroDoc())
                  .orElse("")));

      trazaUsuarioInDTO.setFuncionalidad(CasosUsoPmvcEnum.CUR01134.toString());
    }

    trazaUsuarioInDTO.setResultado(resultado);
    iTrazabilidadService.insertarTrazaUsuario(
        trazaUsuarioInDTO.getFuncionalidad(),
        trazaUsuarioInDTO.getAccion(),
        trazaUsuarioInDTO.getDescripcion(), CodigoRespuestaEnum.EXITOSO);
  }
}
