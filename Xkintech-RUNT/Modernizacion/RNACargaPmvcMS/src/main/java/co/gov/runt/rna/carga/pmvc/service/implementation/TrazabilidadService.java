package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.pmvc.service.ITrazabilidadService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.service.ITrazaCargaService;
import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;
import co.gov.runt.utilidades.model.trazaModel.TrazaNegocioInDTO;
import co.gov.runt.utilidades.model.trazaModel.TrazaUsuarioInDTO;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Clase que implementa las funcionalidades de la interfaz ITrazabilidadService.
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrazabilidadService implements ITrazabilidadService {

  private final ITrazaCargaService trazaCargaService;
  private final InformacionUsuario informacionUsuario;

  @Override
  public void insertarTrazaUsuario(String funcionalidad, String accion, String descripcion, CodigoRespuestaEnum codigoRespuesta) {
    TrazaUsuarioInDTO trazaUsuarioInDTO = new TrazaUsuarioInDTO();
    trazaUsuarioInDTO.setAccion(accion);
    trazaUsuarioInDTO.setDescripcion(descripcion);
    trazaUsuarioInDTO.setFuncionalidad(funcionalidad);
    trazaUsuarioInDTO.setUsuario(informacionUsuario.getIdUsuario().toString());
    trazaUsuarioInDTO.setIp(informacionUsuario.getIp());
    trazaUsuarioInDTO.setResultado(codigoRespuesta);
    trazaUsuarioInDTO.setIdTransaccion(informacionUsuario.getIdTransaccion());
    trazaCargaService.generarTrazaUsuario(trazaUsuarioInDTO, ConstantesPmvc.CARGAPMVCMS);
  }

  @Override
  public void insertarTrazaNegocio(
      String idAsociado, String tipoRegistro, String estado, String descripcion, String idAutoTransito) {
    TrazaNegocioInDTO trazaNegocioInDTO = new TrazaNegocioInDTO();
    trazaNegocioInDTO.setIdTransaccion(informacionUsuario.getIdTransaccion());
    trazaNegocioInDTO.setDescripcion(descripcion);
    trazaNegocioInDTO.setUsuario(informacionUsuario.getIdUsuario().toString());
    trazaNegocioInDTO.setNroDoc(informacionUsuario.getNumDocUsuario());
    trazaNegocioInDTO.setTipoDoc(informacionUsuario.getTipoDocUsuario());
    trazaNegocioInDTO.setEstado(estado);
    trazaNegocioInDTO.setTipoRegistro(tipoRegistro);
    trazaNegocioInDTO.setIdAsociado(idAsociado);
    trazaNegocioInDTO.setIdAutoTransito(idAutoTransito);
    trazaCargaService.generarTrazaNegocio(trazaNegocioInDTO);
  }
}
