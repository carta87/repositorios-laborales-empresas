package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.EstadoModernizacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.MensajesValidacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.pmvc.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.pmvc.library.dto.CambioEstadoPMVCIn;
import co.gov.runt.rna.carga.pmvc.library.service.INotificacionModernizacionService;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.pmvc.service.ISolicitudModernizacionService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.jpa.repository.MensajesValidacionRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudPmvcRepository;
import co.gov.runt.rna.carga.utilidades.service.implementation.ComConstanteService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/** Prueba Unitaria CreiService
 *
 * @author Carlos Tafur
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
class CreiServiceTest {
    @InjectMocks private CreiService creiService;
    @Mock private InformacionUsuario informacionUsuario;
    @Mock private ComConstanteService comConstanteService;
    @Mock private SolicitudPmvcRepository solicitudPmvcRepository;
    @Mock private MensajesValidacionRepository mensajesValidacionRepository;
    @Mock private CambioEstadoSolicitudService cambioEstadoSolicitudService;
    @Mock private OpcionFinRegistroPmvcService opcionFinRegistroPmvcService;
    @Mock private ISolicitudModernizacionService iSolicitudModernizacionService;
    @Spy private INotificacionModernizacionService iNotificacionModernizacionService;

    @Test
    @DisplayName("validar fecha activacion crei -Exitoso")
    void validarFechaActivacionCreiExitoso() throws ElementoNoEncontradoException {
    when(comConstanteService.consultarConstanteValor(
        ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
        ConstantesPMVCLibrary.IVA_CREI_FECHA_INICIO))
        .thenReturn("06/11/2019");
    when(comConstanteService.consultarConstanteValor(
        ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
        ConstantesPMVCLibrary.IVA_CREI_FECHA_FIN))
        .thenReturn("14/02/2025");

        assertEquals(creiService.validarFechaActivacionCrei(), getValor());
    }

    @Test
    @DisplayName("Respuesta IvaCrei - Exitoso")
    void rtaIvaCreiExitoso() throws ErrorGeneralException {
        MensajesValidacionEntity mensajesValidacionEntity = new MensajesValidacionEntity();
        mensajesValidacionEntity.setMensajesvalMsj("");

        when(informacionUsuario.getNumDocUsuario()).thenReturn("123456789");
        when(informacionUsuario.getTipoDocUsuario()).thenReturn("CC");
        when(mensajesValidacionRepository.buscarPorCodigo(ConstantesPmvc.PMVC_MJS_REGSOLI_ACEPTADO_CREI)).thenReturn(mensajesValidacionEntity);
        when(cambioEstadoSolicitudService.cambiarEstadoSolicitud(anyLong(), anyString(), any())).thenReturn(getMensajeCargaOUTExitoso());
        when(solicitudPmvcRepository.consultarSolicitud(1L)).thenReturn(getSolicitudModernizacionEntity());

        ValidacionModernizacionOut resultado = creiService.rtaIvaCrei(1L, true, "tipoModernCodigo");

        assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoRespuesta());
    }

    @Test
    @DisplayName("Cancelar Iva Crei Error - Éxito")
    void cancelarIvaCreiErrorExito() throws ErrorGeneralException {
        when(informacionUsuario.getNumDocUsuario()).thenReturn("123456789");
        when(informacionUsuario.getTipoDocUsuario()).thenReturn("CC");

        when(solicitudPmvcRepository.consultarSolicitud(anyLong())).thenReturn(getSolicitudModernizacionEntity());
        when(cambioEstadoSolicitudService.cambiarEstadoSolicitud(anyLong(), anyString(), any())).thenReturn(getMensajeCargaOUTExitoso());

        ValidacionModernizacionOut resultado = creiService.cancelarIvaCreiError(1L);

        assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoRespuesta());
        assertEquals(ConstantesPmvc.MJS_OK_DESISTIR_IVA_CREI, resultado.getMensaje());
    }

    private boolean getValor() {
        return Boolean.TRUE;
    }

    private SolicitudModernizacionEntity getSolicitudModernizacionEntity(){
        SolicitudModernizacionEntity solicitudModernizacion = new SolicitudModernizacionEntity();
        SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano = new SolicitudProcesoCiudadanoEntity();

        solicitudProcesoCiudadano.setId(1L);
        solicitudProcesoCiudadano.setPlaca("AWM456");
        solicitudModernizacion.setSolicitudProcesoCiudadano(solicitudProcesoCiudadano);

        EstadoModernizacionEntity estadoModernizacionEntity = new EstadoModernizacionEntity();
        estadoModernizacionEntity.setEstadoNombre("APROBADA");
        solicitudModernizacion.setEstadoModernizacion(estadoModernizacionEntity);

        return solicitudModernizacion;
    }

    private MensajeCargaOUT getMensajeCargaOUTExitoso(){
        return new MensajeCargaOUT(Boolean.TRUE, null);
    }
}
