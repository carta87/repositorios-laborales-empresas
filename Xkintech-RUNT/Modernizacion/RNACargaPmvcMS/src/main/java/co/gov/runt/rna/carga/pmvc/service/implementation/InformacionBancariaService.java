package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.BancoEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudReconocimientoEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.TipoCuentaEntity;
import co.gov.runt.rna.carga.pmvc.library.dto.InformacionBancariaDTO;
import co.gov.runt.rna.carga.pmvc.service.IInformacionBancariaService;
import co.gov.runt.rna.carga.utilidades.jpa.repository.BancoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudReconocimientoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.TipoCuentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Clase que implementa las funcionalidades de la interfaz ITrazabilidadService.
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InformacionBancariaService implements IInformacionBancariaService {

    private final BancoRepository bancoRepository;
    private final TipoCuentaRepository tipoCuentaRepository;
    private final SolicitudReconocimientoRepository solicitudReconocimientoRepository;

    @Override
    public List<InformacionBancariaDTO> obtenerInformacionCuentasPropietarios(Long idSolicitud) {
        List<SolicitudReconocimientoEntity> solicitudReconocimientoEntidad = solicitudReconocimientoRepository.findByIdSolreconocimiento(idSolicitud);

        List<InformacionBancariaDTO> informacionBancariaListDTO = new ArrayList<>();
        for(SolicitudReconocimientoEntity listCuenta:solicitudReconocimientoEntidad){

            String nombreBanco = getNombreBanco(listCuenta.getIdBancoSolreconocimiento());
            String nombreCuenta = getNombreTipoCuenta(listCuenta.getIdtCuentaSolreconocimiento());

            InformacionBancariaDTO informacionBancariaDTO = new InformacionBancariaDTO();
            //Raul Triviño: Adición codios de banco y tipo de cuenta - CUR01134
            informacionBancariaDTO.setCodTipoCuentaBancaria(listCuenta.getIdtCuentaSolreconocimiento());
            informacionBancariaDTO.setCodBanco(listCuenta.getIdBancoSolreconocimiento());
            informacionBancariaDTO.setIdInfoBancaria(listCuenta.getIdSolreconocimiento());
            //End Raùl Triviño - CUR01134
            informacionBancariaDTO.setNombreBanco(nombreBanco);
            informacionBancariaDTO.setTipoCuentaBancaria(nombreCuenta);
            informacionBancariaDTO.setNumeroCuentaBancaria(listCuenta.getNumeroCuentaSolreconocimiento());
            informacionBancariaDTO.setNumeroDocumentoPersona(listCuenta.getNroDocuPropietarioSolreconocimiento());
            informacionBancariaDTO.setTipoDocumentoPersona(listCuenta.getTipoDocuPropietarioSolreconocimiento());
            informacionBancariaDTO.setPorcentaje(Integer.parseInt(listCuenta.getPorcentajeSolreconocimiento()));
            informacionBancariaListDTO.add(informacionBancariaDTO);
        }
        return informacionBancariaListDTO;
    }

    private String getNombreBanco(Integer idBanco)  {
        Optional<BancoEntity> bancoOP = bancoRepository.findById(idBanco);
        return bancoOP.map(BancoEntity::getDetalle).orElse(null);
    }

    private String getNombreTipoCuenta(Integer idTipoCuenta) {
        Optional<TipoCuentaEntity> tipoCuentaOP = tipoCuentaRepository.findById(idTipoCuenta);
        return tipoCuentaOP.map(TipoCuentaEntity::getDetalle).orElse(null);
    }
}
