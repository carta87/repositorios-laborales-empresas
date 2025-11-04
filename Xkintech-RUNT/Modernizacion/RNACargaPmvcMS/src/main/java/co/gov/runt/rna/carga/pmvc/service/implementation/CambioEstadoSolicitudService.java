package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.library.dto.CambioEstadoPMVCIn;
import co.gov.runt.rna.carga.pmvc.library.service.ICambiarEstadoService;
import co.gov.runt.rna.carga.pmvc.service.ICambioEstadoSolicitudService;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

/**
 * Clase que implementa las funcionalidades de la interfaz ICambiarEstadoSolicitudModernizacion
 *
 * @author Carlos Tafur.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CambioEstadoSolicitudService implements ICambioEstadoSolicitudService {

    private final InformacionUsuario informacionUsuario;
    private final ICambiarEstadoService iCambiarEstadoService;

    @Override
    @Transactional
    public MensajeCargaOUT cambiarEstadoSolicitud(Long idSolicitud, String codigoEstado, String mensaje) throws ErrorGeneralException {
        CambioEstadoPMVCIn cambioEstadoPMVCIn = new CambioEstadoPMVCIn();
        cambioEstadoPMVCIn.setCodigoEstado(codigoEstado);
        cambioEstadoPMVCIn.setIdSolicitud(idSolicitud);
        String is = (mensaje != null && !mensaje.isEmpty())
                ? Base64.encodeBase64String(mensaje.getBytes(StandardCharsets.UTF_8))
                : null;
        cambioEstadoPMVCIn.setDescripcion(is);
        cambioEstadoPMVCIn.setIdUsuario(informacionUsuario.getNumDocUsuario());
        return iCambiarEstadoService.cambiarEstado(cambioEstadoPMVCIn);
    }
}
