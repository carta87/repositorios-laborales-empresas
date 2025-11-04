package co.gov.rnec.srcw.business.manejadores;

import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.dto.RcdDTO;
import co.gov.rnec.srcw.business.dto.RcmDTO;
import java.util.Date;
import java.util.List;

/**
 * HU-39
 * @author rabdys
 * Interface de métodos de control para gestión de estados RCX
 * 20221101.
 */
public interface IManejadorGestionEstadosRCX {
    
    public List<RcnDTO> buscarPorNAFSRCN_GestionEstados(String numeroDocIdentidadInscrito, String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, String codSexo);
    public List<RcdDTO> buscarPorNAFSRCD_GestionEstados(String numDocIdentidadFallecido, String apellido1Fallecido, String apellido2Fallecido, String nombre1Fallecido, String nombre2Fallecido, Date fechaDefuncion, String codSexo);
    public List<RcmDTO> buscarPorNAFSRCM_GestionEstados(String numDocContrayente, String primerApellidoContrayente, String segundoApellidoContrayente, String primerNombreContrayente, String segundoNombreContrayente, Date fechaCelebracion); 
    
    public void cambiarEstadoRCN(int idRCN, String estadoActual, String estadoNuevo, String loginUsuarioActual);
    public void cambiarEstadoRCD(int idRCD, String estadoActual, String estadoNuevo, String loginUsuarioActual);
    public void cambiarEstadoRCM(int idRCM, String estadoActual, String estadoNuevo, String loginUsuarioActual);
}
