package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.ArchivosSolicitudReconEconoEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudReconocimientoEntity;
import co.gov.runt.rna.carga.pmvc.dto.DatosPropietarioDTO;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.service.IReconocimientoEconomicoService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ArchivosSolicitudReconEconoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudReconocimientoRepository;
import java.util.Date;
import java.util.Optional;
import java.util.List;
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
public class ReconocimientoEconomicoService implements IReconocimientoEconomicoService {

  private final SolicitudReconocimientoRepository solicitudReconocimientoRepository;
  private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  private final ArchivosSolicitudReconEconoRepository archivosSolicitudReconEconoRepository;

  public MensajeCargaOUT registrarSolicitudReconocimiento(
      DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO) {

    MensajeCargaOUT salida = new MensajeCargaOUT(Boolean.FALSE, null);
    salida.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.name());

    for (DatosPropietarioDTO p : datosSolicitudReconoEconoDTO.getListaPropietarios()) {
      int cantidadSol = solicitudReconocimientoRepository.validarRegistroSolNumTipDoc(
          datosSolicitudReconoEconoDTO.getSolicitud(),
          p.getNumeroDocumentoPropietario(),
          p.getTipoDocumentoPropietario());
      if (cantidadSol > 0) {
        log.info("== CUENTA CON MAS DE UNA SOLICITUD registrarSolicitudReconocimiento ==");
        salida.setMensaje(ConstantesPmvc.MSJ_ERROR_REGISTRO_RECONO_EXISTE);
        return salida;
      } else if (cantidadSol == -1) {
        salida.setMensaje(ConstantesPmvc.MSJ_ERROR_REGISTRO_RECONO);
        return salida;
      } else {
        log.info("== PROPIETARIO: {} ==", p.getNumeroDocumentoPropietario());
        SolicitudReconocimientoEntity solicitudReconocimientoEntidad = new SolicitudReconocimientoEntity();
        solicitudReconocimientoEntidad.setFechaRegSolreconocimiento(new Date());
        solicitudReconocimientoEntidad.setIdBancoSolreconocimiento(p.getIdBanco());
        solicitudReconocimientoEntidad.setIdtCuentaSolreconocimiento(p.getIdCuenta());
        solicitudReconocimientoEntidad.setIpRegSolreconocimiento(
            datosSolicitudReconoEconoDTO.getIpRegistro());
        solicitudReconocimientoEntidad.setNroDocuPropietarioSolreconocimiento(
            p.getNumeroDocumentoPropietario());
        solicitudReconocimientoEntidad.setNumeroCuentaSolreconocimiento(p.getNumeroCuenta());
        solicitudReconocimientoEntidad.setPorcentajeSolreconocimiento(p.getPorcentaje());
        solicitudReconocimientoEntidad.setTipoDocuPropietarioSolreconocimiento(
            p.getTipoDocumentoPropietario());
        solicitudReconocimientoEntidad.setUsuarioRegSolreconocimiento(
            datosSolicitudReconoEconoDTO.getUsuarioRegistra());
        Optional<SolicitudProcesoCiudadanoEntity> solicitudCiudadanoEntidad = solicitudProcesoCiudadanoRepository
            .findById(
                datosSolicitudReconoEconoDTO.getSolicitud());
        solicitudReconocimientoEntidad.setSolicitudCiudadanoEntidad(
            solicitudCiudadanoEntidad.get());

        SolicitudReconocimientoEntity entidadGuardada = solicitudReconocimientoRepository
            .save(solicitudReconocimientoEntidad);

        if (entidadGuardada != null) {
          registrarArchivosReconocimiento(
              p,
              solicitudReconocimientoEntidad,
              Integer.parseInt(
                  solicitudCiudadanoEntidad.get().getSubTipoProceso().getId().toString()));
          salida.setExitoso(Boolean.TRUE);
          salida.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
          salida.setMensaje(ConstantesPmvc.MSJ_REGISTRO_EXITOSO_RECONO_ECONO);

        } else {
          salida.setMensaje(ConstantesPmvc.MSJ_ERROR_REGISTRO_RECONO);
        }
      }
    }

    return salida;
  }

  @Override
  public MensajeCargaOUT actualizarSolicitudReconocimiento(DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO) {
    MensajeCargaOUT salida = new MensajeCargaOUT(Boolean.FALSE, null);
    salida.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    List<SolicitudReconocimientoEntity> solAux = solicitudReconocimientoRepository
        .findByIdSolicitud(datosSolicitudReconoEconoDTO.getSolicitud());
    SolicitudReconocimientoEntity auxiliar;
    boolean exitoso = false;

    for (DatosPropietarioDTO p : datosSolicitudReconoEconoDTO.getListaPropietarios()) {
      for (SolicitudReconocimientoEntity sol : solAux) {
        if (p.getNumeroDocumentoPropietario().equals(sol.getNroDocuPropietarioSolreconocimiento())
            && p.getTipoDocumentoPropietario().equals(sol.getTipoDocuPropietarioSolreconocimiento())) {
          auxiliar = sol;
          auxiliar.setFechaRegSolreconocimiento(new Date());
          auxiliar.setIdBancoSolreconocimiento(p.getIdBanco());
          auxiliar.setIdtCuentaSolreconocimiento(p.getIdCuenta());
          auxiliar.setIpRegSolreconocimiento(datosSolicitudReconoEconoDTO.getIpRegistro());
          auxiliar.setNumeroCuentaSolreconocimiento(p.getNumeroCuenta());
          auxiliar.setPorcentajeSolreconocimiento(p.getPorcentaje());
          auxiliar.setUsuarioRegSolreconocimiento(datosSolicitudReconoEconoDTO.getUsuarioRegistra());
          solicitudReconocimientoRepository.save(auxiliar);
          Optional<SolicitudProcesoCiudadanoEntity> solicitudCiudadanoEntidad = solicitudProcesoCiudadanoRepository
              .findById(datosSolicitudReconoEconoDTO.getSolicitud());
          this.actualizarArchivosReconocimiento(p, auxiliar,
              solicitudCiudadanoEntidad.map(solitud -> solitud.getSubTipoProceso().getId().intValue()).orElse(null));
          exitoso = true;
        }
      }
    }

    if (exitoso) {
      salida.setExitoso(Boolean.TRUE);
      salida.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      salida.setMensaje(ConstantesPmvc.MSJ_ACTUALIZACION_EXITOSO_RECONO_ECONO);
    } else {
      salida.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
      salida.setMensaje(ConstantesPmvc.MSJ_ERROR_REGISTRO_RECONO);
    }
    return salida;
  }

  private void actualizarArchivosReconocimiento(DatosPropietarioDTO datosPropietarioDTO,
      SolicitudReconocimientoEntity solicitudReconocimientoEntidad, Integer idSubProceso) {
    List<ArchivosSolicitudReconEconoEntity> totalArchivos = archivosSolicitudReconEconoRepository
        .findByIdSolicitudReconocimiento(solicitudReconocimientoEntidad.getIdSolreconocimiento());
    ArchivosSolicitudReconEconoEntity archivosSolicitudReconEconoEntidad = new ArchivosSolicitudReconEconoEntity();
    boolean actualizo = false;

    for (DatosArchivoReconoEconoDTO a : datosPropietarioDTO.getListArchivo()) {
      for (ArchivosSolicitudReconEconoEntity arc : totalArchivos) {
        if (a.getIdAnexo().intValue() == arc.getIdTipoAnexoSolRecno().intValue()) {
          arc.setEstado(ConstantesPmvc.ARCHIVO_ANTERIOR);
          archivosSolicitudReconEconoRepository.save(arc);
          actualizo = true;
          break;
        }
      }
      if (!actualizo) {
        archivosSolicitudReconEconoEntidad.setExtensionArchivoSolRecno(a.getExtensionArchivo());
        archivosSolicitudReconEconoEntidad.setIdSubProcesArchivoSolRecno(idSubProceso);
        archivosSolicitudReconEconoEntidad.setIdTipoAnexoSolRecno(a.getIdAnexo());
        archivosSolicitudReconEconoEntidad.setNombreArchivoSolRecno(a.getNombreArchivo());
        archivosSolicitudReconEconoEntidad.setPathArchivoSolRecno(a.getPathArchivo());
        archivosSolicitudReconEconoEntidad.setSolicitudReconocimientoEntidad(solicitudReconocimientoEntidad);
        archivosSolicitudReconEconoEntidad.setEstado(ConstantesPmvc.ARCHIVO_ACTUAL);
        archivosSolicitudReconEconoRepository.save(archivosSolicitudReconEconoEntidad);
      }
    }
  }

  private void registrarArchivosReconocimiento(
      DatosPropietarioDTO datosPropietarioDTO,
      SolicitudReconocimientoEntity solicitudReconocimientoEntidad,
      Integer idSubProceso) {
    for (DatosArchivoReconoEconoDTO a : datosPropietarioDTO.getListArchivo()) {
      ArchivosSolicitudReconEconoEntity archivosSolicitudReconEconoEntidad = new ArchivosSolicitudReconEconoEntity();

      archivosSolicitudReconEconoEntidad.setExtensionArchivoSolRecno(a.getExtensionArchivo());
      archivosSolicitudReconEconoEntidad.setIdSubProcesArchivoSolRecno(idSubProceso);
      archivosSolicitudReconEconoEntidad.setIdTipoAnexoSolRecno(a.getIdAnexo());
      archivosSolicitudReconEconoEntidad.setNombreArchivoSolRecno(a.getNombreArchivo());
      archivosSolicitudReconEconoEntidad.setPathArchivoSolRecno(a.getPathArchivo());
      archivosSolicitudReconEconoEntidad.setSolicitudReconocimientoEntidad(
          solicitudReconocimientoEntidad);
      archivosSolicitudReconEconoEntidad.setEstado(ConstantesPmvc.ARCHIVO_ACTUAL);

      archivosSolicitudReconEconoRepository.save(archivosSolicitudReconEconoEntidad);
    }
  }
}
