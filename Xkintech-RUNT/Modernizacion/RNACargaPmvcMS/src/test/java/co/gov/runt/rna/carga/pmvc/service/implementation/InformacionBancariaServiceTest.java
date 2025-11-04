package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.BancoEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudReconocimientoEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.TipoCuentaEntity;
import co.gov.runt.rna.carga.utilidades.jpa.repository.BancoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudReconocimientoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.TipoCuentaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Prueba Unitaria InformacionBancariaService
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
public class InformacionBancariaServiceTest {

    @InjectMocks private InformacionBancariaService informacionBancariaService;
    @Mock private BancoRepository bancoRepository;
    @Mock private TipoCuentaRepository tipoCuentaRepository;
    @Mock private SolicitudReconocimientoRepository solicitudReconocimientoRepository;

    @Test
    @DisplayName("obtener informacion cuentas propietarios Exitoso")
    void obtenerInformacionCuentasPropietariosExitoso() {
        when(solicitudReconocimientoRepository.findByIdSolreconocimiento(anyLong())).thenReturn(Collections.singletonList(getSolicitudReconocimientoEntity()));
        when(bancoRepository.findById(anyInt())).thenReturn(getBancoEntity());
        when(tipoCuentaRepository.findById(anyInt())).thenReturn(getTipoCuentaEntity());

        assertNotNull(informacionBancariaService.obtenerInformacionCuentasPropietarios(1L));
    }

    private Optional<TipoCuentaEntity> getTipoCuentaEntity() {
        TipoCuentaEntity tipoCuentaEntity = new TipoCuentaEntity();
        tipoCuentaEntity.setDetalle("CORRIENTE");
        return Optional.of(tipoCuentaEntity);
    }

    private Optional<BancoEntity> getBancoEntity() {
        BancoEntity bancoEntity = new BancoEntity();
        bancoEntity.setDetalle("BANCO DE OCCIDENTE");
        return Optional.of(bancoEntity);
    }

    public  SolicitudReconocimientoEntity getSolicitudReconocimientoEntity() {
        SolicitudReconocimientoEntity entity = new SolicitudReconocimientoEntity();
        entity.setIdSolreconocimiento(1L);
        entity.setTipoDocuPropietarioSolreconocimiento("Cedula");
        entity.setNroDocuPropietarioSolreconocimiento("123456789");
        entity.setIdtCuentaSolreconocimiento(1);
        entity.setIdBancoSolreconocimiento(1);
        entity.setNumeroCuentaSolreconocimiento("123456");
        entity.setPorcentajeSolreconocimiento("50%");
        entity.setUsuarioRegSolreconocimiento("usuario123");
        entity.setIpRegSolreconocimiento("192.168.1.1");
        entity.setPorcentajeSolreconocimiento("100");
        return entity;
    }
}
